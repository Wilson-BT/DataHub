package com.dpline.api.tablequery;

import cn.hutool.core.collection.CollectionUtil;
import com.dpline.common.Constants;
import com.dpline.common.utils.PropertyUtils;
import com.dpline.common.utils.SqlSplitter;
import com.dpline.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class StarRocksTableQuerySql {

    private static Logger logger = LoggerFactory.getLogger(StarRocksTableQuerySql.class);

//    private static long QUERY_TIMEOUT = 300L;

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

    public static List<String> getTableBasicInfoSql(String database, String table){
        return Collections.singletonList(String.format("select table_schema,table_name,engine,table_type,table_rows,data_length,create_time,update_time,table_comment from information_schema.tables where table_schema='%s' and table_name='%s'", database, table));
    }


    public static List<String> parseDownloadSql(String catelog,String database,long timeOut,String sql) {
        return getWholeSql(catelog, database, timeOut, parseDownloadSql(sql));
    }

    public static List<String> parseSql(String catalog,String database,String sql,long timeOut,int limit) {
        return getWholeSql(catalog, database, timeOut, parseSql(sql,limit));
    }

    public static List<String> getWholeSql(String catalog, String database, long queryTimeOut, List<String> sqlList) {
        if (CollectionUtil.isEmpty(sqlList)){
            return new ArrayList<>();
        }
        ArrayList<String> sqlListNew = new ArrayList<>();
        if (queryTimeOut > 0){
            sqlListNew.add("set query_timeout = " + queryTimeOut);
        }
        // 如果语句里面有set query_timeout 语句，则不添加
        if(StringUtils.isNotEmpty(catalog)){
            sqlListNew.add("set catalog " + catalog);
        }
        if(StringUtils.isNotEmpty(database)){
            sqlListNew.add("use " + database);
        }
        sqlListNew.addAll(sqlList);
        return sqlListNew;
    }

    public static List<String> getNoQueryOutSqlList(String catalog, String database, List<String> sqlList) {
        if (CollectionUtil.isEmpty(sqlList)){
            return new ArrayList<>();
        }
        ArrayList<String> sqlListNew = new ArrayList<>();
        // 如果语句里面有set query_timeout 语句，则不添加
        if(StringUtils.isNotEmpty(catalog)){
            sqlListNew.add("set catalog " + catalog);
        }
        sqlListNew.addAll(sqlList);
        return sqlListNew;
    }

    private static List<String> parseSql(String sql, int limit) {
        // 所有select 都加上limit
        List<String> sqlList = SqlSplitter.splitSql(sql).stream()
            .map(sqlItem -> {
                // 清理SQL语句前后的换行符、回车符、空格和分号
                // 移除前后的换行符和回车符
                sqlItem = sqlItem.trim().replaceAll("^[\n]+|[\n]+$", "").replaceAll("^[\r\n]+|[\n\r]+$", "");
                
                // 移除末尾的分号
                if (sqlItem.endsWith(";")) {
                    sqlItem = sqlItem.substring(0, sqlItem.length() - 1);
                }
                
                // 我只想判断 select 语句结尾是否是 limit 数字，比如 limit 111 或者 limit 000,222 这两种方式
                 if (sqlItem.toLowerCase().startsWith("select")) {
                    // 使用正则表达式匹配 SQL 中是否已经包含 LIMIT 语句
                    Pattern limitPattern = Pattern.compile("\\blimit\\s+(\\d+)(?:\\s*,\\s*\\d+)?\\s*$|\\blimit\\s+\\d+\\s*,\\s*(\\d+)\\s*$", java.util.regex.Pattern.CASE_INSENSITIVE);
                    Matcher matcher = limitPattern.matcher(sqlItem);
                    
                    if (matcher.find()) {
                        // SQL 中已经包含 LIMIT 语句
                        String limitStr = matcher.group(1);
                        if (limitStr == null) {
                            // 处理 LIMIT x,y 格式，取第二个参数
                            limitStr = matcher.group(2);
                        }
                        
                        if (limitStr != null) {
                            int sqlLimit = Integer.parseInt(limitStr);
                            if (sqlLimit > 1000) {
                                // 如果大于 1000，则替换为 1000
                                sqlItem = sqlItem.substring(0, matcher.start()) + "limit 1000" + sqlItem.substring(matcher.end());
                                logger.debug("LIMIT 值超过 1000，已限制为 1000: {}", sqlItem);
                            }
                        }
                    } else {
                        // SQL 中没有 LIMIT 语句，添加 LIMIT 子句
                        int finalLimit = limit > 1000 ? 1000 : limit;
                        sqlItem += " limit " + finalLimit;
                    }
                }
                
                logger.debug("清理后的SQL: {}", sqlItem);
                return sqlItem;
            })
            .filter(sqlItem -> {
                // 使用正则表达式排除 use database 和 set catalog 语句
                String trimmedSql = sqlItem.trim().toLowerCase();
                
                // 排除 use database 语句 (匹配 "use" 后跟空格和数据库名)
                 if (trimmedSql.matches("^use\\s+\\w+.*")) {
                     logger.debug("排除 USE 语句: {}", sqlItem);
                     return false;
                 }
                
                // 排除 set catalog 语句 (匹配 "set catalog" 后跟空格和catalog名)
                if (trimmedSql.matches("^set\\s+catalog\\s+\\w+.*")) {
                    logger.debug("排除 SET CATALOG 语句: {}", sqlItem);
                    return false;
                }
                
                // 排除空语句
                if (trimmedSql.isEmpty()) {
                    return false;
                }
                
                return true;
            })
            .collect(Collectors.toList());
            
//        logger.info("执行SQL: {}", sqlList);
        if (sqlList.isEmpty()){
            logger.error("SQL语句不能为空");
            throw new RuntimeException("SQL语句不能为空");
        }
        return sqlList;
    }


    private static List<String> parseDownloadSql(String sql) {
        int limitMax = PropertyUtils.getInt(Constants.DATAQUERY_EXPORT_MAX_NUM);
        // 所有select 都加上limit
        List<String> sqlList = SqlSplitter.splitSql(sql).stream().map(
                sqlItem -> {
                    // 清理SQL语句前后的换行符、回车符、空格和分号
                    // 移除前后的换行符和回车符
                    sqlItem = sqlItem.trim().replaceAll("^[\n\r]+|[\n\r]+|[\n]+$", "");
                    // 我只想判断 select 语句结尾是否是 limit 数字，比如 limit 111 或者 limit 000,222 这两种方式
                    // 在解析出来的limit 和 limitMax 之间选择最小值
                    if (sqlItem.toLowerCase().startsWith("select")) {
                        // 使用正则表达式匹配 SQL 中是否已经包含 LIMIT 语句
                        Pattern limitPattern = Pattern.compile("\\blimit\\s+(\\d+)(?:\\s*,\\s*\\d+)?\\s*$|\\blimit\\s+\\d+\\s*,\\s*(\\d+)\\s*$", java.util.regex.Pattern.CASE_INSENSITIVE);
                        Matcher matcher = limitPattern.matcher(sqlItem);

                        if (matcher.find()) {
                            // SQL 中已经包含 LIMIT 语句
                            String limitStr = matcher.group(1);
                            if (limitStr == null) {
                                // 处理 LIMIT x,y 格式，取第二个参数
                                limitStr = matcher.group(2);
                            }

                            if (limitStr != null) {
                                int sqlLimit = Math.min(Integer.parseInt(limitStr), limitMax);
                                sqlItem = String.format("%s limit %s %s",sqlItem.substring(0, matcher.start()),sqlLimit, sqlItem.substring(matcher.end()));
                                logger.debug("LIMIT 值超过 1000，已限制为 1000: {}", sqlItem);
                            }
                        } else {
                            // SQL 中没有 LIMIT 语句，添加 LIMIT 子句
                            int finalLimit = limitMax;
                            sqlItem += " limit " + finalLimit;
                        }
                    }

                    // 移除末尾的分号
                    if (sqlItem.endsWith(";")) {
                        sqlItem = sqlItem.substring(0, sqlItem.length() - 1);
                    }
                    logger.debug("清理后的SQL: {}", sqlItem);
                    return sqlItem;
                }
        ).filter(sqlItem -> {
            // 使用正则表达式排除 use database 和 set catalog 语句
            String trimmedSql = sqlItem.trim().toLowerCase();

            // 排除 use database 语句 (匹配 "use" 后跟空格和数据库名)
            if (trimmedSql.matches("^use\\s+\\w+.*")) {
                logger.debug("排除 USE 语句: {}", sqlItem);
                return false;
            }

            // 排除 set catalog 语句 (匹配 "set catalog" 后跟空格和catalog名)
            if (trimmedSql.matches("^set\\s+catalog\\s+\\w+.*")) {
                logger.debug("排除 SET CATALOG 语句: {}", sqlItem);
                return false;
            }

            // 排除空语句
            if (trimmedSql.isEmpty()) {
                return false;
            }

            return true;
        }).collect(Collectors.toList());
        logger.info("执行SQL: {}", sqlList);
        if (sqlList.isEmpty()){
            logger.error("SQL语句不能为空");
            throw new RuntimeException("SQL语句不能为空");
        }
        return sqlList;
    }


}
