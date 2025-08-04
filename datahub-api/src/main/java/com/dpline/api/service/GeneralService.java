package com.dpline.api.service;

import com.dpline.api.interceptor.ContextUtils;
import com.dpline.common.enums.RoleType;
import org.springframework.stereotype.Service;


public class GeneralService {

    /**
     * 是不是管理员
     *
     * @return
     */
    public boolean isAdmin(){
        return ContextUtils.getUser().map(role -> {
            return role.getRoleType().equals(RoleType.ADMIN);
        }).orElse(false);
    }
}
