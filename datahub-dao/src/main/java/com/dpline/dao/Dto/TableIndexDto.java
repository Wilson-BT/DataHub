package com.dpline.dao.Dto;

import lombok.Data;

import java.util.List;

/**
 * 表索引信息DTO
 * 
 * @author DataHub Team
 */
@Data
public class TableIndexDto {
    
    /**
     * 索引名称
     */
    private String name;
    
    /**
     * 索引类型
     */
    private String type;
    
    /**
     * 索引包含的字段列表
     */
    private List<String> columns;
    
    /**
     * 是否唯一索引
     */
    private Boolean unique;
} 