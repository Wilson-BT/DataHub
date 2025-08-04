package com.dpline.dao.Dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * SQL笔记DTO类
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SqlNoteDto implements Serializable{
    
    /**
     * 笔记ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 标签页ID
     */
    private String tabId;
    
    /**
     * 笔记名称
     */
    private String title;
    
    /**
     * SQL内容
     */
    private String content;


    private Long dataSourceId;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
} 