package com.dpline.api.security;


import com.dpline.api.config.Result;

import java.util.Map;

public interface Authenticator {
    /**
     * Verifying legality via username and password
     * @param username user name
     * @param password user password
     * @return result object
     */
    Result<Map<String, String>> authenticate(String username, String password,String ip);

}
