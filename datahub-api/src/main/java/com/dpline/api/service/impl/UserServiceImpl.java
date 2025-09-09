package com.dpline.api.service.impl;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.UserService;
import com.dpline.api.utils.EncryptionUtils;
import com.dpline.api.utils.JWTUtils;
import com.dpline.api.utils.PageRows;
import com.dpline.api.utils.ServiceUtil;
import com.dpline.common.enums.State;
import com.dpline.common.utils.Asserts;
import com.dpline.common.utils.ExceptionUtil;
import com.dpline.dao.entity.AccessToken;
import com.dpline.dao.entity.User;
import com.dpline.dao.mapper.AccessTokenMapper;
import com.dpline.dao.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static net.sf.jsqlparser.util.validation.metadata.NamedObject.user;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    UserMapper userMapper;

    @Autowired
    AccessTokenMapper accessTokenMapper;

    @Autowired
    JWTUtils jWTUtils;


    /**
     * 查询 user 用户
     * @param name
     * @return
     */
    @Override
    public User queryUser(String name) {
        return userMapper.queryUserByName(name);
    }

    @Override
    public User queryUserById(Long id) {
        return userMapper.selectByUserId(id);
    }

    @Override
    public String createToken(User user) {
        String token = jWTUtils.createToken(UUID.randomUUID().toString(),
                String.valueOf(user.getId()),
                user.getUserName(),
                null);
        // 将token 存到数据库
        AccessToken accessToken = new AccessToken();
        try {
            accessToken.setToken(token);
            accessToken.setUserId(user.getId());
            accessTokenMapper.deleteByUserId(user.getId());
            accessTokenMapper.insert(accessToken);
            return token;
        } catch (Exception e) {
            log.error("Code generate error: {}", ExceptionUtil.stacktraceToString(e));
        }
        return null;
    }

    /**
     * delete old and insert new
     * @return
     */
    @Override
    public String refreshToken() {
        User user = userMapper.selectByUserId(ContextUtils.getUserId());
        return createToken(user);
    }

    @Override
    public User queryUserByIdAndToken(Long id, String token) {
        return userMapper.queryUserByIdAndToken(id,token);
    }

    /**
     * 列出所有用户
     * @return
     */
    @Override
    public Result<Object> listUsers(Integer pageNo,Integer pageSize,String userName) throws ExecutionException {
        PageRows pageRows = PageRows.builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
        ServiceUtil.executePagination(pageRows, ()-> Collections.singletonList(userMapper.listUsers(userName)));
        return Result.success(pageRows);
    }

    @Override
    public Result<Object> updateUser(User user) {
        String userCode = user.getUserCode();
        User originUser = userMapper.selectByUserCode(userCode);
        originUser.setEmail(user.getEmail());
        originUser.setPhone(user.getPhone());
        originUser.setUserName(user.getUserName());
        if (Asserts.isNotNull(user.getRoleId())){
            originUser.setRoleId(user.getRoleId());
        }
        if(Asserts.isNotNull(user.getPassword())){
            originUser.setPassword(EncryptionUtils.getMd5(user.getPassword()));
        }
        userMapper.updateById(originUser);
        return Result.success(StatusEnum.SUCCESS);
    }

    @Override
    public Result<Object> deleteUser(String ids) {
        // TODO 如果角色已经被绑定了，则不能删除, 需要等到用户模块做完来完善
        List<Long> idList = Arrays.stream(ids.split(",")).map(Long::parseLong).collect(Collectors.toList());
        if (idList.isEmpty()){
            Result.error(StatusEnum.ROLE_NOT_EXIST);
        }
        // delete role,将 user 的状态设置为1
        userMapper.disabledUser(idList);
        // delete all relation
        return Result.success(StatusEnum.SUCCESS);
    }

    @Override
    public Result<Object> insertUser(User user) {
        // 是否存在同样的code，存在就报错
        if (Asserts.isNotNull(userMapper.selectByUserCode(user.getUserCode()))){
            return Result.error(StatusEnum.USER_ALREADY_EXIST);
        }
        // 该用set
        User newUser = new User();
        newUser.setUserName(user.getUserName());
        newUser.setUserCode(user.getUserCode());
        newUser.setPassword(EncryptionUtils.getMd5(user.getPassword()));
        newUser.setEmail(user.getEmail());
        newUser.setState(State.TRUE);
        newUser.setRoleId(user.getRoleId());
        newUser.setPhone(user.getPhone());
        return Result.success(userMapper.insert(newUser));
    }

    @Override
    public Result<Object> userDetails() {
        Long userId = ContextUtils.getUserId();
        return Result.success(userMapper.selectByUserId(userId));
    }

    @Override
    public Result<Object> searchUser(String userCode) {
        List<User> users = userMapper.selectByUserName(userCode);
        return Result.success(users);
    }

    /**
     * 根据用户名和密码查询用户
     * @param userName
     * @param password
     * @return
     */
    @Override
    public User queryUserByNameAndPassword(String userName, String password) {
        return userMapper.queryUserByNameAndPassword(userName, EncryptionUtils.getMd5(password));
    }

    @Override
    public User getUserByUserName(String userName) {
        return userMapper.queryUserByName(userName);
    }

    @Override
    public Result<Object> getSimpleUserList(String userName) {
        List<User> users = userMapper.listUsers(userName);
        return Result.success(users);
    }

    @Override
    public Result<Object> updatePassword(String oldPassword, String newPassword) {
        // 首先验证旧密码
        String oldMd5 = EncryptionUtils.getMd5(oldPassword);
        String newMd5 = EncryptionUtils.getMd5(newPassword);
        Boolean pass = ContextUtils.getUser().map(user -> {
            return oldMd5.equals(newMd5);
        }).orElse(false);
        if (!pass){
            return Result.error(StatusEnum.USER_PASSWORD_ERROR);
        }
        //获取当前用户所有信息
        try {
            userMapper.updatePassWordById(ContextUtils.getUserId(), newMd5);
            ContextUtils.getUser().ifPresent(user -> {
                user.setPassword(newMd5);
            });
            return Result.success(StatusEnum.SUCCESS);
        } catch (Exception e){
            log.error(ExceptionUtil.stacktraceToString(e));
            return Result.error(StatusEnum.UPDATE_EXCEPTION);
        }
    }
}
