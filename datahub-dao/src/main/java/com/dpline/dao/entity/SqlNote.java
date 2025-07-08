package com.dpline.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


/**
 * SQL笔记实体类
 */
@Data
@TableName("dt_sql_note")
public class SqlNote extends GenericModel{
    
    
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
    @TableField("note_name")
    private String noteName;
    
    /**
     * SQL内容
     */
    @TableField("sql_content")
    private String sqlContent;
    
    /**
     * 查询限制条数
     */
    @TableField("limit_num")
    private Integer limitNum;
    
} 