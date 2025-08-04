package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.dao.entity.User;

import java.util.concurrent.ExecutionException;

public interface UserService {
    User queryUser(String name);

    User queryUserById(Long id);

    String createToken(User user);

    String refreshToken();


    User queryUserByNameAndPassword(String userName, String password);

    User getUserByUserName(String userName);

    User queryUserByIdAndToken(Long id, String token);

    Result<Object> listUsers(Integer pageNo,Integer pageSize,String userName) throws ExecutionException;

    Result<Object> updateUser(User user);

    Result<Object> deleteUser(String ids);

    Result<Object> insertUser(User user);

    Result<Object> userDetails();

    Result<Object> searchUser(String userName);

    Result<Object> getSimpleUserList(String userName);

    Result<Object> updatePassword(String oldPassword, String newPassword);
}
