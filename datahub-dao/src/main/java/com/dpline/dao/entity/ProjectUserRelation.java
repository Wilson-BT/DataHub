package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dpline.common.enums.ProjectRole;
import lombok.Data;

@Data
@TableName("dt_project_user_relation")
public class ProjectUserRelation  extends GenericModel {

    private static final long serialVersionUID = 1L;

    /**
     * user id
     */
    @TableField("user_id")
    private Long userId;

    /**
     *
     */
    @TableField("project_id")
    private Long projectId;
    /**
     * 用户角色，
     */
    @TableField("project_role")
    private ProjectRole projectRole;

}
