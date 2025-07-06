package com.dpline.api.tablequery;

import com.dpline.common.enums.DbType;
import com.dpline.common.utils.StringUtils;

public class TableQuerySql {
    public static String getInformationQuerySql(String database, String table) {
        return String.format("select column_name,column_type,column_key,is_nullable,column_default,column_comment from information_schema.columns where table_schema='%s' and table_name='%s'",
                database,table);

    }

    public static String getShowColumnSql(String catalog, String database, String table) {
        if(StringUtils.isEmpty(catalog)){
            return String.format("show columns from %s.%s",database,table);
        }
        return String.format("show columns from %s.%s.%s",catalog,database,table);
    }


    public static String getTableDDLQuerySql(String catalog, String database, String table) {
        return String.format("show create table %s.%s.%s",catalog,database,table);
    }

    public static String getTablePreviewQuerySql(String catalog, String database, String table, Integer limit) {
        if(StringUtils.isEmpty(catalog)){
            return String.format("select * from %s.%s limit %d", database, table, limit);
        }
        return String.format("select * from %s.%s.%s limit %d",catalog, database, table, limit);
    }

}
