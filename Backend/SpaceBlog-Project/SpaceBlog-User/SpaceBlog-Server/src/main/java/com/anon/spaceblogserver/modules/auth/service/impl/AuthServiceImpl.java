package com.anon.spaceblogserver.modules.auth.service.impl;

import com.alibaba.fastjson.JSON;
import com.anon.common.POJO.DTO.UserLoginDTO;
import com.anon.spaceblogserver.modules.auth.POJO.ChangePasswordDTO;
import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.Entity.Role;
import com.anon.common.POJO.Entity.User;
import com.anon.common.POJO.VO.UserInfoVO;
import com.anon.common.POJO.VO.UserLoginVO;
import com.anon.common.constant.*;
import com.anon.common.exception.ClientException;
import com.anon.spaceblogserver.modules.auth.exception.AvatarTypeErrorException;
import com.anon.spaceblogserver.modules.auth.exception.LoginErrorException;
import com.anon.common.utils.JwtUtil;
import com.anon.framework.security.entity.MyUserDetails;
import com.anon.spaceblogserver.modules.auth.exception.LogoutErrorException;
import com.anon.spaceblogserver.modules.auth.exception.RegisterErrorException;
import com.anon.spaceblogserver.modules.auth.mapper.AuthMapper;
import com.anon.spaceblogserver.modules.auth.service.AuthService;
import com.anon.spaceblogserver.modules.file.api.FileReadApi;
import com.anon.spaceblogserver.modules.file.api.FileWriteApi;
import com.anon.spaceblogserver.modules.user.POJO.entity.UserProfile;
import com.anon.spaceblogserver.modules.user.api.UserReadApi;
import com.anon.spaceblogserver.modules.user.api.UserWriteApi;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Autowired
    @Qualifier("registerCodeRedisTemplate")
    private RedisTemplate<String,Object> registerCodeRedisTemplate;


    @Autowired
    private AuthMapper authMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    @Autowired
    private UserWriteApi userWriteApi;

    @Autowired
    private UserReadApi userReadApi;

    @Autowired
    private FileWriteApi fileWriteApi;

    @Autowired
    private FileReadApi fileReadApi;


//    /**
//     * 通过角色ID集合查询权限列表(启用状态的权限)
//     * 查询到的权限不会重复
//     * @param roleIds   角色ID集合
//     * @return  权限集合
//     */
//    @Override
//    public List<Permission> selectPermissionsByRoleIds(Set<Long> roleIds) {
//        return authMapper.selectPermissionsByRoleIds(roleIds);
//    }


    @Override
    public UserLoginVO login(UserLoginDTO userLoginDTO, HttpServletResponse response){
        String account = userLoginDTO.getAccount();
        String password = userLoginDTO.getPassword();
        Boolean remember = userLoginDTO.getRemember();
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(account,password);

        //若remember为null,默认为false
        if (remember == null){
            remember = false;
        }
        //认证用户
        AuthenticationManager authenticationManager = null;
        try {
            authenticationManager = authenticationConfiguration.getAuthenticationManager();
        } catch (Exception e) {
            log.info("错误逻辑");
            throw new RuntimeException(e);
        }
        Authentication authenticate = null;
        try {
            authenticate = authenticationManager.authenticate(authenticationToken);
        } catch (BadCredentialsException e) {
            log.info("账号或密码错误");
            throw new LoginErrorException("账号或密码错误");
        } catch (UsernameNotFoundException e){
            log.info("用户不存在");
            throw new LoginErrorException("账号或密码错误");
        } catch (AccountStatusException e){
            throw new LoginErrorException(HttpStatus.FORBIDDEN, "该用户已被停用");
        } catch (Exception e){
            throw new LoginErrorException("登录失败" + e.getMessage());
        }
        //获取MyUserDetails
        Object principal = authenticate.getPrincipal();
        MyUserDetails myUserDetails = (MyUserDetails) principal;
        // 验证用户状态是否为启用
        Long userId = myUserDetails.getUser().getId();

        //根据remember生成JWT令牌
        //JWT 过期时间使用统一的绝对上限（365天兜底），真正的会话有效期由 Redis 滑动续期控制
        Map<String,Object> claims = new HashMap<>();
        claims.put("userId",userId);
        claims.put("remember",remember);
        //绑定设备指纹：令牌只在生成指纹的设备上有效，防止令牌被复制到其他设备使用
        String deviceId = userLoginDTO.getDeviceId();
        if (deviceId != null && !deviceId.isEmpty()) {
            claims.put("deviceId", deviceId);
        }
        String token = JwtUtil.generateToken(claims, JwtConstant.LOGIN_ABSOLUTE_EXPIRATION_TIME);
        //登录态按 token 维度存储，每个设备拥有独立 key，支持多设备同时在线与按设备登出
        String userLoginKey = RedisKeyConstants.USER_LOGIN + userId + ":" + token;
        int cookieMaxAge;
        if (remember){
            redisTemplate.opsForValue().set(userLoginKey, JSON.toJSONString(myUserDetails),30, TimeUnit.DAYS);
            cookieMaxAge = HttpHeaderFieldConstant.COOKIE_MAX_AGE_REMEMBER;
        }else {
            redisTemplate.opsForValue().set(userLoginKey,JSON.toJSONString(myUserDetails),3, TimeUnit.HOURS);
            cookieMaxAge = HttpHeaderFieldConstant.COOKIE_MAX_AGE_NOT_REMEMBER;
        }

        // 若认证后发生并发改密，等改密事务结束再确认，避免旧密码创建的会话逃过清理。
        if (!myUserDetails.getPassword().equals(authMapper.currentPassword(userId))) {
            redisTemplate.delete(userLoginKey);
            throw new LoginErrorException("账号或密码错误");
        }

        // 设置 HttpOnly Cookie
        setAuthCookie(response, token, cookieMaxAge);

        User user = myUserDetails.getUser();
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setRememberMe(remember);
        userInfoVO.setId(user.getId());
        userInfoVO.setUsername(userReadApi.getUsernameByUserId(user.getId()));
        //BeanUtils.copyProperties(user,userInfoVO);      //从user复制属性 -> id,username
        userInfoVO.setAvatar(userReadApi.getUserAvatarUrlByUserId(user.getId()));
        log.info("从user复制属性到userInfoVO后 -> :{}",userInfoVO);

        //获取rolesCode
        List<Role> roles = userReadApi.selectRolesByUserId(user.getId());
        Set<Long> roleIds = new HashSet<>();
        List<String> rolesCode = new ArrayList<>();
        for (Role role : roles) {
            roleIds.add(role.getId());
            rolesCode.add(role.getRoleCode());
        }
        List<String> permsCode = null;
        if (!roleIds.isEmpty()) {
            //获取permsCode
            List<Permission> permissions = userReadApi.selectPermissionsByRoleIds(roleIds);
            permsCode = new ArrayList<>();
            for (Permission permission : permissions) {
                permsCode.add(permission.getPermCode());
            }
        }else {
            rolesCode = null;
        }
        //封装rolesCode,permsCode到userInfoVO
        userInfoVO.setRolesCode(rolesCode);
        userInfoVO.setPermsCode(permsCode);
        log.info("封装完毕的userInfoVO :{}",userInfoVO);

        //封装UserLoginVO
        return UserLoginVO.builder()
                .userInfoVO(userInfoVO)
                .build();
    }

    /**
     * 设置认证 HttpOnly Cookie
     * @param response  HttpServletResponse
     * @param token     JWT Token
     * @param maxAge    Cookie 最大存活时间（秒）
     */
    private void setAuthCookie(HttpServletResponse response, String token, int maxAge) {
        Cookie cookie = new Cookie(HttpHeaderFieldConstant.COOKIE_NAME_Authorization, token);
        cookie.setHttpOnly(true);           // 防止 JavaScript 访问，抵御 XSS
        cookie.setSecure(false);            // 开发环境使用 HTTP，生产环境应设为 true
        cookie.setPath("/");                // 全站有效
        cookie.setMaxAge(maxAge);           // 过期时间
        cookie.setAttribute("SameSite", "Lax"); // 防止 CSRF，允许顶级导航携带 Cookie
        response.addCookie(cookie);
        log.info("已设置认证 Cookie -> maxAge: {}秒", maxAge);
    }

    /**
     * 清除认证 Cookie
     * @param response  HttpServletResponse
     */
    private void clearAuthCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(HttpHeaderFieldConstant.COOKIE_NAME_Authorization, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);                // 立即过期
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);
        log.info("已清除认证 Cookie");
    }

    @Transactional
    @Override
    public void register(UserRegisterDTO userRegisterDTO,MultipartFile file) {
        User user = userReadApi.getUserByAccount(userRegisterDTO.getAccount());
        if (user != null){
            log.info("账号已存在 -> {}",userRegisterDTO.getAccount());
            throw new RegisterErrorException(HttpStatus.BAD_REQUEST,"账号已存在");
        }
        //检查数据是否包含空格
        checkForUserRegisterDTOSpaces(userRegisterDTO);
        //注册码必填校验
        String registerKey = userRegisterDTO.getRegisterKey();
        if (registerKey == null || registerKey.trim().isEmpty()) {
            log.info("注册码不能为空");
            throw new RegisterErrorException(HttpStatus.BAD_REQUEST, "注册码不能为空");
        }
        registerKey = registerKey.trim();
        //校验注册码是否有效（从 Redis db 8 获取；key 存在即未过期）
        String registerCodeKey = RedisKeyConstants.REGISTER_CODE + registerKey;
        if (!Boolean.TRUE.equals(registerCodeRedisTemplate.hasKey(registerCodeKey))) {
            throw new RegisterErrorException(HttpStatus.BAD_REQUEST, "注册码无效或已过期");
        }
        //邮箱为可选项，填写则校验格式
        String email = userRegisterDTO.getEmail();
        boolean emailPresent = email != null && !email.trim().isEmpty();
        if (emailPresent) {
            String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
            if (!email.matches(emailRegex)) {
                throw new RegisterErrorException("邮箱格式不正确");
            }
        }


            //先创建新用户,再上传头像
            String avatarUrl = UserDefaultConstants.USER_DEFAULT_AVATAR;
            userRegisterDTO.setAvatarUrl(avatarUrl);
            Long userId = userWriteApi.createDefaultNewUser(userRegisterDTO);

            if (file != null){
                avatarUrl = uploadAvatar(file,userId);
            }
            log.info("用户创建成功,用户头像上传到OSS成功,用户id -> {}",userId);
            // 创建用户资料记录
            UserProfile userProfile = new UserProfile();
            userProfile.setUserId(userId);
            userProfile.setUsername(userRegisterDTO.getUsername());
            userProfile.setAccount(userRegisterDTO.getAccount());
            userProfile.setEmail(userRegisterDTO.getEmail());
            userProfile.setAvatarUrl(avatarUrl);
            userProfile.setArticleCount(0);
            userProfile.setStarCount(0);
            userProfile.setLikeCount(0);
            int userProfileRows = userWriteApi.createUserProfile(userProfile);
            if (userProfileRows != 1){
                log.error("用户资料记录插入失败");
                throw new RegisterErrorException("注册失败");
            }
            log.info("用户资料记录插入成功");
            //注册完全成功后删除注册码（一次性使用）
            registerCodeRedisTemplate.delete(registerCodeKey);
    }

    /**
     * 检查用户注册信息中的空格
     * 若包含空格,则抛出异常
     * 不检查是否为null
     * @param dto  用户注册信息
     */
    @Override
    public void checkForUserRegisterDTOSpaces(UserRegisterDTO dto) {
        // 检查 account 是否包含空格
        if (dto.getAccount().contains(" ")) {
            throw new RegisterErrorException("账号不能包含空格");
        }

        // 检查 username 是否包含空格
        if (dto.getUsername().contains(" ")) {
            throw new RegisterErrorException("用户名不能包含空格");
        }

        // 检查 password 是否包含空格
        if (dto.getPassword().contains(" ")) {
            throw new RegisterErrorException("密码不能包含空格");
        }

        if (dto.getEmail() != null && dto.getEmail().contains(" ")) {
            throw new RegisterErrorException("邮箱不能包含空格");
        }

        if (dto.getRegisterKey() != null && dto.getRegisterKey().contains(" ")) {
            throw new RegisterErrorException("注册密钥不能包含空格");
        }
    }


    /**
     * 上传用户头像
     * @param file  用户头像文件
     * @param userId  用户id
     * @return  头像url
     */
    @Override
    public String uploadAvatar(MultipartFile file, Long userId) {
        boolean isAvatarType = fileReadApi.checkFileType(file, FileTypeConstants.USER_AVATAR);
        if (!isAvatarType) {
            throw new AvatarTypeErrorException("文件类型错误");
        }
 
        log.info("上传用户头像 -> {}",file);
        return fileWriteApi.uploadImage(file, FilePathConstants.USER + userId + FilePathConstants.USER_AVATAR);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordDTO dto, HttpServletResponse response) {
        Long userId = userReadApi.getCurrentUserId();
        if (userId == null) {
            throw new ClientException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        String oldPassword = dto.getOldPassword();
        String newPassword = dto.getNewPassword();
        if (oldPassword == null || newPassword == null ||
                !oldPassword.matches("[0-9a-f]{64}") || !newPassword.matches("[0-9a-f]{64}")) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "密码格式错误");
        }
        if (oldPassword.equals(newPassword)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "新密码不能与当前密码相同");
        }
        String previous = authMapper.passwordForChange(userId);
        if (previous == null || !passwordEncoder.matches(oldPassword, previous)) {
            throw new ClientException(HttpStatus.BAD_REQUEST, "当前密码错误");
        }
        if (authMapper.replacePassword(userId, previous, passwordEncoder.encode(newPassword)) != 1) {
            throw new ClientException(HttpStatus.CONFLICT, "账号已变更，请重新登录");
        }

        ScanOptions options = ScanOptions.scanOptions()
                .match(RedisKeyConstants.USER_LOGIN + userId + ":*").count(500).build();
        List<String> sessions = new ArrayList<>();
        try (var cursor = redisTemplate.scan(options)) {
            cursor.forEachRemaining(sessions::add);
        }
        if (!sessions.isEmpty()) {
            redisTemplate.delete(sessions);
        }
        clearAuthCookie(response);
        SecurityContextHolder.clearContext();
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        // 无论登录态如何，先清除浏览器中缓存的认证 Cookie，防止无效凭证残留
        clearAuthCookie(response);
        // 从请求 Cookie 中提取当前设备的 token
        String token = extractTokenFromCookie(request);
        // 利用Spring Security获取用户信息
        Long currentUserId = userReadApi.getCurrentUserId();
        if (currentUserId == null || token == null || token.isEmpty()){
            // 未登录/登录凭证无效：Cookie 已清除，向前端返回 401 提示登录凭证错误
            log.warn("登出时未获取到有效登录凭证");
            throw new LogoutErrorException(HttpStatus.UNAUTHORIZED, "登录凭证错误");
        }
        // 只删除当前设备（当前 token）的登录态，不影响其他设备的登录
        redisTemplate.delete(RedisKeyConstants.USER_LOGIN + currentUserId + ":" + token);
        log.info("用户 {} 当前设备登出成功，已清除该设备的登录缓存", currentUserId);
    }

    /**
     * 从请求 Cookie 中提取当前设备的 JWT Token
     * @param request HttpServletRequest
     * @return token 字符串，未找到则返回 null
     */
    private String extractTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (HttpHeaderFieldConstant.COOKIE_NAME_Authorization.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    @Override
    public Boolean check() {
        Long currentUserId = userReadApi.getCurrentUserId();
        return currentUserId != null;
    }

}
