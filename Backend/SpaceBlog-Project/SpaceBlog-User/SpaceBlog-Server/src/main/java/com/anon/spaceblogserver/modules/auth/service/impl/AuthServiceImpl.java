package com.anon.spaceblogserver.modules.auth.service.impl;

import com.alibaba.fastjson.JSON;
import com.anon.common.POJO.DTO.UserLoginDTO;
import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.Entity.Role;
import com.anon.common.POJO.Entity.User;
import com.anon.common.POJO.VO.UserInfoVO;
import com.anon.common.POJO.VO.UserLoginVO;
import com.anon.common.constant.*;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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
    private AuthMapper authMapper;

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
    public UserLoginVO login(UserLoginDTO userLoginDTO){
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
            throw new LoginErrorException("用户不存在");
        } catch (Exception e){
            throw new LoginErrorException("登录失败" + e.getMessage());
        }
        //获取MyUserDetails
        Object principal = authenticate.getPrincipal();
        MyUserDetails myUserDetails = (MyUserDetails) principal;

        //根据remember生成JWT令牌
        Map<String,Object> claims = new HashMap<>();
        claims.put("userId",myUserDetails.getUser().getId());
        String token;
        String userLoginKey = RedisKeyConstants.USER_LOGIN + myUserDetails.getUser().getId().toString();
        if (remember){
            token = JwtUtil.generateToken(claims, JwtConstant.LOGIN_REMEMBER_EXPIRATION_TIME);
            redisTemplate.opsForValue().set(userLoginKey, JSON.toJSONString(myUserDetails),30, TimeUnit.DAYS);
        }else {
            token = JwtUtil.generateToken(claims, JwtConstant.LOGIN_NOT_REMEMBER_EXPIRATION_TIME);
            redisTemplate.opsForValue().set(userLoginKey,JSON.toJSONString(myUserDetails),3, TimeUnit.HOURS);
        }
        User user = myUserDetails.getUser();
        log.info("user属性 -> {}",user);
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
                .token(token)
                .userInfoVO(userInfoVO)
                .build();
    }

    @Transactional
    @Override
    public void register(UserRegisterDTO userRegisterDTO,MultipartFile file) {
        User user = userReadApi.getUserByAccount(userRegisterDTO.getAccount());
        log.info("查询到的用户是否为空 -> {}",user);
        if (user != null){
            throw new RegisterErrorException(HttpStatus.BAD_REQUEST,"账号已存在");
        }
        //检查数据是否包含空格
        checkForUserRegisterDTOSpaces(userRegisterDTO);
        //检查邮箱或注册密钥是否存在一个
        String email = userRegisterDTO.getEmail();
        String registerKey = userRegisterDTO.getRegisterKey();
        boolean emailPresent = email != null && !email.trim().isEmpty();
        boolean registerKeyPresent = registerKey != null && !registerKey.trim().isEmpty();
        if (!emailPresent && !registerKeyPresent) {
            log.info("邮箱和注册密钥至少存在一个");
            throw new RegisterErrorException("邮箱和注册密钥至少存在一个");
        }
        // 如果提供了邮箱，验证邮箱格式
        if (emailPresent) {
            String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
            if (!email.matches(emailRegex)) {
                throw new RegisterErrorException("邮箱格式不正确");
            }
        }
        //TODO 如果有密钥,验证注册密钥是否合法(从redis中获取)；想了想Email就不管这么严,符合格式就能通过

        //创建新用户,为新用户创建默认角色、默认权限
//        try {
//            //先创建新用户,再上传头像
//            String avatarUrl = UserDefaultConstants.USER_DEFAULT_AVATAR;
//            userRegisterDTO.setAvatarUrl(avatarUrl);
//            Long userId = userWriteApi.createDefaultNewUser(userRegisterDTO);
//
//            if (file != null){
//                avatarUrl = uploadAvatar(file,userId);
//            }
//            log.info("用户创建成功,用户头像上传到OSS成功,用户id -> {}",userId);
//            User user1 = new User();
//            user1.setId(userId);
//            user1.setAvatarUrl(avatarUrl);
//            log.info("更新用户头像");
//            int updatedRows = userWriteApi.updateUser(user1);
//
//            // 创建用户资料记录
//            UserProfile userProfile = new UserProfile();
//            userProfile.setUserId(userId);
//            userProfile.setUsername(userRegisterDTO.getUsername());
//            userProfile.setAccount(userRegisterDTO.getAccount());
//            userProfile.setEmail(userRegisterDTO.getEmail());
//            userProfile.setAvatarUrl(avatarUrl);
//            userProfile.setArticleCount(0);
//            userProfile.setStarCount(0);
//            userProfile.setLikeCount(0);
//            int userProfileRows = userWriteApi.createUserProfile(userProfile);
//            if (userProfileRows != 1){
//                log.error("用户资料记录插入失败");
//                throw new RegisterErrorException("注册失败");
//            }
//            log.info("用户资料记录插入成功");
//
//        } catch (AvatarTypeErrorException e) {
//            throw new AvatarTypeErrorException("头像类型错误");
//        } catch (Exception e){
//            String message = e.getMessage();
//            log.error("用户注册失败,错误信息 -> {}",message);
//            e.printStackTrace();
//            throw new RegisterErrorException("注册失败");
//        }

            //先创建新用户,再上传头像
            String avatarUrl = UserDefaultConstants.USER_DEFAULT_AVATAR;
            userRegisterDTO.setAvatarUrl(avatarUrl);
            Long userId = userWriteApi.createDefaultNewUser(userRegisterDTO);

            if (file != null){
                avatarUrl = uploadAvatar(file,userId);
            }
            log.info("用户创建成功,用户头像上传到OSS成功,用户id -> {}",userId);
//            User user1 = new User();
//            user1.setId(userId);
//            user1.setAvatarUrl(avatarUrl);
//            log.info("更新用户头像");
//            int updatedRows = userWriteApi.updateUser(user1);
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

        if (dto.getEmail().contains(" ")) {
            throw new RegisterErrorException("邮箱不能包含空格");
        }

        if (dto.getRegisterKey().contains(" ")) {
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
    public void logout() {
        //利用Spring Security获取用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails)authentication.getPrincipal();
            Long userId = userDetails.getUser().getId();
            //删除redis中的token
            redisTemplate.delete(RedisKeyConstants.USER_LOGIN + userId);
        }else {
            throw new LogoutErrorException("登出失败");
        }
    }
}
