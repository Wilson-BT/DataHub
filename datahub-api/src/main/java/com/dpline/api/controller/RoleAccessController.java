package com.dpline.api.controller;

import com.dpline.api.aop.AccessLogAnnotation;
import com.dpline.api.config.Result;
import com.dpline.api.service.AccessService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/access")
@RestController
public class RoleAccessController {

    @Autowired
    AccessService accessService;

    /**
     * get access list
     *
     * @return Result<Object>
     */
    @GetMapping("/user_route/list")
    @AccessLogAnnotation
    public Result<Object> getRouteList(){
        return accessService.getAccessList();
    }


    @GetMapping("/role_route/list")
    @AccessLogAnnotation
    public Result<Object> getRouteListByRole(@RequestParam(value = "roleId", required = false) Long roleId){
        return accessService.getAccessListByRoleId(roleId);
    }

}
