package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.dao.Dto.RoleAccess;

import java.util.concurrent.ExecutionException;

public interface RoleService {

    Result<Object> createRole(RoleAccess roleAccess) throws ExecutionException;

    Result<Object> deleteRole(String ids);

    Result<Object> updateRole(RoleAccess roleAccess) throws ExecutionException;

    Result<Object> getRoleList(Integer pageNo, Integer pageSize,String roleName) throws ExecutionException;

    Result<Object> nameList();

    boolean systemAdmin();


}
