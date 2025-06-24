package com.dpline.datasource.mysql;


import com.dpline.common.enums.DbType;
import com.dpline.datasource.BaseConnectionParam;
import com.dpline.datasource.CommonDataSourceClient;

public class MySQLDataSourceClient extends CommonDataSourceClient {

    public MySQLDataSourceClient(BaseConnectionParam baseConnectionParam, DbType dbType) {
        super(baseConnectionParam, dbType);
    }

}
