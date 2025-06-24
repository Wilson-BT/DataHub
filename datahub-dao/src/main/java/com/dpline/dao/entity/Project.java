package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dpline.common.enums.ProjectRole;
import lombok.Data;

@Data
@TableName("dt_project")
public class Project extends GenericModel {

    /**
     * project_name VARCHAR(255)
     */
    @TableField("project_name")
    private String projectName;

    /**
     * project
     */
    @TableField("description")
    private String description;

    /**
     * 用户在项目中的角色
     */
    @TableField(exist = false)
    private ProjectRole projectRole;

    /**
     * 项目用户的姓名
     */
    @TableField(exist = false)
    private String userName;

    /**
     * 项目用户的id
     */
    @TableField(exist = false)
    private Long userId;

    @TableField(exist = false)
    private String userCode;
}
