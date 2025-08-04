package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dpline.common.enums.RoleType;
import com.dpline.common.enums.State;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@TableName("dt_role")
public class Role extends GenericModel {

    /**
     * role name
     */
    @TableField("role_name")
    private String roleName;

    /**
     * role type
     */
    @TableField("role_type")
    @EnumValue
    private RoleType roleType;

    /**
     * remark message
     */
    @TableField("remark")
    private String remark;

    /**
     * 模块
     */
    @TableField(exist = false)
    private String accessModuleIds;


}
