package com.dpline.api.request;

import lombok.Data;

/**
 * 保存SQL笔记请求类
 */
@Data
public class SaveSqlNoteRequest {
        
    /**
     * 笔记名称
     */
    private String noteName;

    /**
     * 标签页ID
     */
    private String tabId;
    
    /**
     * SQL内容
     */
    private String sqlContent;
    
    /**
     * 查询限制条数
     */
    private Integer limitNum;
} 