package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dpline.common.enums.RoleType;
import com.dpline.common.enums.State;
import jdk.net.SocketFlow;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@TableName("dt_user")
public class User extends GenericModel {

    @TableField("user_name")
    private String userName;
    /**
     * role id
     */
    @TableField("role_id")
    private Long roleId;
    /**
     * role name
     */
    @TableField(exist = false)
    private String roleName;

    /**
     * 用户编码
     */
    @TableField("user_code")
    private String userCode;

    /**
     * 密码
     */
    @TableField("password")
    private String password;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 状态
     */
    @TableField("state")
    private State state;


    /**
     * 角色类型
     */
    private RoleType roleType;

}
