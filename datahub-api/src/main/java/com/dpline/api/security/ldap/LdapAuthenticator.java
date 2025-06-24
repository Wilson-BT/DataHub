package com.dpline.api.security.ldap;

import com.dpline.api.security.AbstractAuthenticator;
import com.dpline.api.service.UserService;
import com.dpline.dao.entity.User;
import org.springframework.beans.factory.annotation.Autowired;

public class LdapAuthenticator extends AbstractAuthenticator {

    @Autowired
    private UserService usersService;

    @Autowired
    LdapService ldapService;

    @Override
    public User login(String userName, String password) {
        User user = null;
        String ldapEmail = ldapService.ldapLogin(userName, password);
        if (ldapEmail != null) {
            //check if user exist
            user = usersService.getUserByUserName(userName);
            if (user == null) {
                user = new User();
                user.setUserName(userName);
                user.setEmail(ldapEmail);
            }
        }
        return user;
    }

    @Override
    public String createToken(User user) {
        return usersService.createToken(user);
    }
}
