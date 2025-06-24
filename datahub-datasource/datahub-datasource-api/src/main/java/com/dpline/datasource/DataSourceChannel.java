package com.dpline.datasource;


import com.dpline.common.enums.DbType;

public interface DataSourceChannel {

    DataSourceClient createDataSourceClient(BaseConnectionParam baseConnectionParam, DbType dbType);
}
