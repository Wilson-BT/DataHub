package com.dpline.api.controller;

import com.dpline.api.config.Result;
import com.dpline.api.service.RoleService;
import com.dpline.dao.Dto.RoleAccess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;


@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    RoleService roleService;

    @GetMapping("/list")
    public Result<Object> list(@RequestParam("pageNo") Integer pageNo,
                           @RequestParam("pageSize") Integer pageSize,
                           @RequestParam(value = "roleName",required = false) String roleName) throws ExecutionException {
        return roleService.getRoleList(pageNo, pageSize, roleName);
    }

    @PostMapping("/delete")
    public Result<Object> delete(@RequestParam(value = "ids") String ids){
        return roleService.deleteRole(ids);
    }

    @PostMapping("/update")
    public Result<Object> update(@RequestBody RoleAccess roleAccess) throws ExecutionException {
        return roleService.updateRole(roleAccess);
    }

    @PostMapping("/add")
    public Result<Object> add(@RequestBody RoleAccess roleAccess) throws ExecutionException {
        return roleService.createRole(roleAccess);
    }

    @GetMapping("/name/list")
    public Result<Object> nameList() throws ExecutionException {
        return roleService.nameList();
    }


}
