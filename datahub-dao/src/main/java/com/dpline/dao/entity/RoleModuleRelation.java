package com.dpline.dao.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@TableName("dt_role_module_relation")
public class RoleModuleRelation extends GenericModel {

    @TableField("role_id")
    private Long roleId;

    @TableField("module_id")
    private Long moduleId;
}
