package com.dpline.api.controller;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.UserService;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.entity.User;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.concurrent.ExecutionException;

@RequestMapping("/user")
@RestController
public class UserController {

    @Autowired
    UserService userService;
    /**
     *
     * get user info
     * @return
     */
    @GetMapping("/info")
    public Result<Object> getUserInfo(){
        Long userId = ContextUtils.getUserId();
        if(Asserts.isNull(userId)){
            Result<Object> error = Result.error(StatusEnum.USER_NOT_AUTHORIZED);
            return error;
        }
        User user = userService.queryUserById(userId);
        user.setPassword("");
        return Result.success(user);
    }

    @GetMapping("/list")
    public Result<Object> listUsers(@RequestParam("pageNo") Integer pageNo,
                                    @RequestParam("pageSize") Integer pageSize,
                                    @RequestParam(value = "userName",required =  false) String userName) throws ExecutionException {
        return userService.listUsers(pageNo,pageSize,userName);
    }

    @PostMapping("/update")
    public Result<Object> updateUser(@RequestBody User user){
        return userService.updateUser(user);
    }
    @PostMapping("/create")
    public Result<Object> insertUser(@RequestBody User user){
        return userService.insertUser(user);
    }


    @PostMapping("/delete")
    public Result<Object> deleteUser(@RequestParam("ids") String ids){
        return userService.deleteUser(ids);
    }

    @GetMapping("/detail")
    public Result<Object> userDetail(){
        return userService.userDetails();
    }

    @PostMapping("/search")
    public Result<Object> searchUser(@RequestParam("userCode") String userCode){
        return userService.searchUser(userCode);
    }

    @GetMapping("/simpleList")
    public Result<Object> getSimpleUserList(@RequestParam(value = "userName", required = false) String userName){
        return userService.getSimpleUserList(userName);
    }

    /**
     * 更新密码
     * @param oldPassword
     * @return
     */
    @PostMapping("/password/update")
    public Result<Object> updatePassword(@RequestParam(value = "oldPassword") String oldPassword,
                                         @RequestParam(value = "newPassword") String newPassword){
        return userService.updatePassword(oldPassword, newPassword);
    }
}
