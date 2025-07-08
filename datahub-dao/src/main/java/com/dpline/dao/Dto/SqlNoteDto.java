package com.dpline.dao.Dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * SQL笔记DTO类
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SqlNoteDto {
    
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
    private String noteName;
    
    /**
     * SQL内容
     */
    private String sqlContent;
    
    /**
     * 查询限制条数
     */
    private Integer limitNum;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
} 