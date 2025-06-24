package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.dao.Dto.RoleAccess;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface AccessService {

    Result<Object> getAccessList();

    Result<Object> grantModuleAccess(RoleAccess roleAccess);


}
