package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.dao.Dto.RoleAccess;


public interface AccessService {

    Result<Object> getAccessList();

    Result<Object> grantModuleAccess(RoleAccess roleAccess);


    Result<Object> getAccessListByRoleId(Long roleId);
}
