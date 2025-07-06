package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 数据源用户关系实体类
 * 表名：dt_datasource_user_relation
 * 用于维护数据源与用户的关系映射
 */
@Data
@TableName("dt_datasource_user_relation")
public class DataSourceUserRelation extends GenericModel {

    private static final long serialVersionUID = 1L;

    /**
     * 数据源ID
     */
    @TableField("datasource_id")
    private Long dataSourceId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 状态
     * 0: 禁用
     * 1: 启用
     */
    @TableField("status")
    private Integer status;

} 