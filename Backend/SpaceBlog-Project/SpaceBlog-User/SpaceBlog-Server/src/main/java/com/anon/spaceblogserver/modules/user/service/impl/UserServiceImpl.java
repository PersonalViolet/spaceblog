package com.anon.spaceblogserver.modules.user.service.impl;


import com.alibaba.fastjson.JSON;
import com.anon.common.POJO.DTO.UserLoginDTO;
import com.anon.common.POJO.DTO.UserRegisterDTO;
import com.anon.common.POJO.Entity.Permission;
import com.anon.common.POJO.Entity.Role;
import com.anon.common.POJO.Entity.User;
import com.anon.common.POJO.VO.UserInfoVO;
import com.anon.common.POJO.VO.UserLoginVO;
import com.anon.common.constant.*;
import com.anon.common.core.domain.AjaxResult;
import com.anon.spaceblogserver.modules.auth.exception.LoginErrorException;
import com.anon.spaceblogserver.modules.file.api.FileReadApi;
import com.anon.spaceblogserver.modules.file.api.FileWriteApi;
import com.anon.spaceblogserver.modules.file.service.FileService;
import com.anon.spaceblogserver.modules.file.service.FileStorageService;
import com.anon.spaceblogserver.modules.user.api.UserApi;
import com.anon.spaceblogserver.modules.user.exception.AvatarTypeErrorException;
import com.anon.spaceblogserver.modules.user.exception.RoleCodeNotFoundException;
import com.anon.common.utils.JwtUtil;
import com.anon.framework.security.entity.MyUserDetails;
import com.anon.spaceblogserver.modules.user.exception.UserNotLoginException;
import com.anon.spaceblogserver.modules.user.mapper.PermissionMapper;
import com.anon.spaceblogserver.modules.user.mapper.RoleMapper;
import com.anon.spaceblogserver.modules.user.mapper.UserMapper;
import com.anon.spaceblogserver.modules.auth.service.AuthService;
import com.anon.spaceblogserver.modules.user.service.UserService;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;


    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private PermissionMapper permissionMapper;


    @Autowired
    private FileReadApi fileReadApi;
    @Autowired
    private FileWriteApi fileWriteApi;

    @Autowired
    private FileStorageService fileStorageService;


    /**
     * 根据唯一account查询用户
     * @return  返回用户
     */
    @Override
    public User getUserByAccount(String account) {
        return userMapper.selectUserByAccount(account);
    }

    /**
     * 通过用户ID查询角色列表
     * (查询到的角色是启用状态)
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<Role> selectRolesByUserId(Long userId) {
        return userMapper.selectRolesByUserId(userId);
    }

    /**
     * 弃用,迁移到Auth模块
     * @param userLoginDTO  包含account,password,remember
     * @return
     */
    @Deprecated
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
        if (remember){
            token = JwtUtil.generateToken(claims, JwtConstant.LOGIN_REMEMBER_EXPIRATION_TIME);
            redisTemplate.opsForValue().set(myUserDetails.getUser().getId().toString(),JSON.toJSONString(myUserDetails),30, TimeUnit.DAYS);
        }else {
            token = JwtUtil.generateToken(claims, JwtConstant.LOGIN_NOT_REMEMBER_EXPIRATION_TIME);
            redisTemplate.opsForValue().set(myUserDetails.getUser().getId().toString(),JSON.toJSONString(myUserDetails),3, TimeUnit.HOURS);
        }
        User user = myUserDetails.getUser();
        log.info("user属性 -> {}",user);
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user,userInfoVO);      //从user复制属性 -> id,username,avatar
        log.info("从user复制属性到userInfoVO后 -> :{}",userInfoVO);

        //获取rolesCode
        List<Role> roles = selectRolesByUserId(user.getId());
        Set<Long> roleIds = new HashSet<>();
        List<String> rolesCode = new ArrayList<>();
        for (Role role : roles) {
            roleIds.add(role.getId());
            rolesCode.add(role.getRoleCode());
        }
        List<String> permsCode = null;
        if (!roleIds.isEmpty()) {
            //获取permsCode
//            List<Permission> permissions = authService.selectPermissionsByRoleIds(roleIds);
            List<Permission> permissions = roleMapper.selectPermissionsByRoleIds(roleIds);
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
     * 弃用,迁移到Auth模块
     * @param userRegisterDTO  包含account,username,password,avatar,email,registerKey
     */
    @Deprecated
    @Override
    public void register(UserRegisterDTO userRegisterDTO) {
        //验证registerKey
        String registerKey = userRegisterDTO.getRegisterKey();
    }



    /**
     * 插入单个用户,并关联角色
     * @param user  插入的用户
     * @param roleCode  要关联的角色编码
     * @return  插入的用户ID
     */
    @Transactional
    public Long insertSingleUser(User user,Set<String> roleCode) {
        //TODO perm表还没进行处理，只处理了user和role表

        // 通过角色编码获取角色
        Set<Role> roles = roleMapper.selectByRoleCodes(roleCode);
        if (roles == null || roles.isEmpty()) {
            throw new RoleCodeNotFoundException("角色编码不存在");
        }
        Set<Long> roleIds = new HashSet<>();
        for (Role role : roles) {
             roleIds.add(role.getId());
        }
        int userRows = userMapper.insertUser(user);
        Long userId = user.getId();
        // 插入用户角色关联
        if (roleIds != null && !roleIds.isEmpty()) {
            userMapper.insertUserRole(userId, roleIds);
        }
        return userId;
    }


    /**
     *
     * @param userRegisterDTO   用户提交的注册信息
     * @return  返回新用户ID
     */
    @Transactional
    @Override
    public Long createDefaultNewUser(UserRegisterDTO userRegisterDTO) {
        //1.封装新用户,为新用户的密码进行加密
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        userRegisterDTO.setPassword(bCryptPasswordEncoder.encode(userRegisterDTO.getPassword()));
        User user = new User();
        BeanUtils.copyProperties(userRegisterDTO,user);
        user.setStatus(UserStatusConstants.USER_STATUS_ENABLE);

        Set<String> roleCode = new HashSet<>();
        roleCode.add(RoleConstants.ROLE_CODE_DEFAULT_USER);

        //2.插入新用户,并使新用户关联默认角色和权限
        Long userId = insertSingleUser(user,roleCode);

        //3.返回新用户ID
        return userId;
    }



    /**
     * 更新用户头像
     * 仅支持登录状态的用户
     * 目前支持jpg,png格式
     * @param file  img文件
     * @return  url路径
     */
    @Override
    public String updateAvatar(MultipartFile file) {
        //1.获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        //2.判断用户是否登录
        if (authentication != null && authentication.getPrincipal() != null){
            MyUserDetails userDetails = (MyUserDetails)authentication.getPrincipal();
            User user = userDetails.getUser();
            Long userId = user.getId();
            boolean isType = fileReadApi.checkFileType(file, FileTypeConstants.USER_AVATAR);
            if (!isType) {
                throw new AvatarTypeErrorException("文件类型错误");
            }
            //3.上传文件
            return fileWriteApi.uploadImage(file, FilePathConstants.USER + userId + FilePathConstants.USER_AVATAR);
        }else {
            throw new UserNotLoginException("用户未登录");
        }
    }

    @Override
    public List<Permission> selectPermissionsByRoleIds(Set<Long> roleIds) {
        return roleMapper.selectPermissionsByRoleIds(roleIds);
    }

    //TODO UPDATE语句都应该添加基础字段的属性,如admin_update_by,你应该通过注解+AOP实现
    @Override
    public int updateUser(User user) {
        return userMapper.updateUser(user);
    }


    //TODO UPDATE语句都应该添加基础字段的属性,如admin_update_by
    @Override
    public int updateUserWithVersion(User user) {
        return userMapper.updateUserWithVersion(user);
    }

    @Override
    public String getUserFilePath() {
        //1.获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        //2.判断用户是否登录
        if (authentication != null && authentication.getPrincipal() != null){
            MyUserDetails userDetails = (MyUserDetails)authentication.getPrincipal();
            User user = userDetails.getUser();
            Long userId = user.getId();
            return FilePathConstants.USER + userId;
        }else {
            throw new UserNotLoginException("用户未登录");
        }
    }

    @Override
    public String getUserAvatarFilePath() {
        //1.获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        //2.判断用户是否登录
        if (authentication != null && authentication.getPrincipal() != null){
            MyUserDetails userDetails = (MyUserDetails)authentication.getPrincipal();
            User user = userDetails.getUser();
            Long userId = user.getId();
            return FilePathConstants.USER + userId + FilePathConstants.USER_AVATAR;
        }else {
            throw new UserNotLoginException("用户未登录");
        }
    }

    @Override
    public Long getCurrentUserId() {
        // 获取当前用户ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof MyUserDetails)) {
            return null;
        }
        MyUserDetails userDetails = (MyUserDetails) principal;
        return userDetails.getUser().getId();
    }

    @Override
    public Integer getUserStatusByUserId(Long userId) {
        User user = userMapper.selectUserById(userId);
        return user.getStatus();
    }


}
