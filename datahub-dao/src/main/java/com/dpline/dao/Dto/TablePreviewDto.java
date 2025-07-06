package com.dpline.dao.Dto;

import lombok.Data;

import java.util.List;

/**
 * 表数据预览DTO
 * 
 * @author DataHub Team
 */
@Data
public class TablePreviewDto {
    
    /**
     * 表名
     */
    private String tableName;
    
    /**
     * 数据库名
     */
    private String database;
    
    /**
     * Catalog名称（可选）
     */
    private String catalog;
    
    /**
     * 列名列表
     */
    private List<String> columns;
    
    /**
     * 数据行列表
     */
    private List<List<Object>> rows;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 限制条数
     */
    private Integer limit;
} 