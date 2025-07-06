package com.dpline.dao.Dto;

import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

/**
 * 表结构信息DTO
 * 
 * @author DataHub Team
 */
@Data
public class TableStructureDto {
    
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
     * 表注释
     */
    private String comment;
    
    /**
     * 字段列表
     */
    private List<TableColumnDto> columns;
    
    /**
     * 表类型（表/视图）
     */
    private String tableType;

    public void addTableColumnList(TableColumnDto tableColumnDto){
        if (columns == null) {
            columns = Lists.newArrayList();
        }
        columns.add(tableColumnDto);
    }

} 