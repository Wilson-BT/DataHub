package com.dpline.api.security.passwd;

import com.dpline.api.security.AbstractAuthenticator;
import com.dpline.api.service.UserService;
import com.dpline.dao.entity.User;
import org.springframework.beans.factory.annotation.Autowired;


public class PasswordAuthenticator extends AbstractAuthenticator {
    
    @Autowired
    private UserService userService;

    @Override
    public User login(String userName, String password) {
        return userService.queryUserByNameAndPassword(userName, password);
    }

    @Override
    public String createToken(User user) {
        return userService.createToken(user);
    }

}
