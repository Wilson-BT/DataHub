package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * SQL笔记实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("dt_sql_note")
public class SqlNote extends GenericModel {
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 标签页ID
     */
    @TableField("tab_id")
    private String tabId;
    
    /**
     * 笔记名称
     */
    @TableField("title")
    private String title;
    
    /**
     * SQL内容
     */
    @TableField("content")
    private String content;


    /**
     * 数据源ID
     */
    @TableField("datasource_id")
    private Long dataSourceId;

} 