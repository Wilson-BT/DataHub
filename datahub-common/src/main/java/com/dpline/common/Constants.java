package com.dpline.common;

public class Constants {
    public static final int CODE_FAIL = 400;
    public static final int CODE_SUCCESS = 200;
    public static final int CODE_EXCETPTION = -1;
    public static final String DEFAULT_SUCCESS_MESSAGE = "SUCCESS";
    public static final String DEFAULT_SYSTEM_ERROR_MESSAGE = "系统异常";

    public static final String SESSION_ID = "sessionId";

    /**
     * http header
     */
    public static final String HTTP_HEADER_UNKNOWN = "unKnown";

    /**
     * http X-Forwarded-For
     */
    public static final String HTTP_X_FORWARDED_FOR = "X-Forwarded-For";

    /**
     * http X-Real-IP
     */
    public static final String HTTP_X_REAL_IP = "X-Real-IP";


    public static final String COMMA = ",";

    public static final String TOKEN_FLAG = "token";

    public static final String BLANK = "";

    public static final String DATASOURCE_ENCRYPTION_SALT_DEFAULT = "!@#$%^&*";

    public static final String DOUBLE_SLASH = "//";
    /**
     * COLON :
     */
    public static final String COLON = ":";

    /**
     * AT SIGN @
     */
    public static final String AT_SIGN = "@";

    /**
     * SEMICOLON ;
     */
    public static final String SEMICOLON = ";";

    /**
     * EQUAL_SIGN =
     */
    public static final String EQUAL_SIGN = "=";


    /**
     * jdbc url
     */
    public static final String JDBC_MYSQL = "jdbc:mysql://";

    public static final String COM_MYSQL_CJ_JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    public static final String MYSQL_VALIDATION_QUERY = "select 1";

    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

    public static final String APP_HOME = "APP_HOME";

    public static final String COMMON_PROPERTIES_PATH = "/common.properties";


    public static final String DATAQUERY_EXPORT_MAX_NUM = "DATAQUERY_EXPORT_MAX_NUM";

    public static long QUERY_TIMEOUT = 300L;
}
