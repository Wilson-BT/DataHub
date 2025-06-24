package com.dpline.datasource.mysql;


import com.dpline.common.enums.DbType;
import com.dpline.datasource.BaseConnectionParam;
import com.dpline.datasource.DataSourceChannel;
import com.dpline.datasource.DataSourceClient;

public class MySQLDataSourceChannel implements DataSourceChannel {

    @Override
    public DataSourceClient createDataSourceClient(BaseConnectionParam baseConnectionParam, DbType dbType) {
        return new MySQLDataSourceClient(baseConnectionParam, dbType);
    }
}
