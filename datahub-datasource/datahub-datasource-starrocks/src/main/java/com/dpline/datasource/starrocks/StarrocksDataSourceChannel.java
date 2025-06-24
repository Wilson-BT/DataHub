package com.dpline.datasource.starrocks;


import com.dpline.common.enums.DbType;
import com.dpline.datasource.BaseConnectionParam;
import com.dpline.datasource.DataSourceChannel;
import com.dpline.datasource.DataSourceClient;

public class StarrocksDataSourceChannel implements DataSourceChannel {

    @Override
    public DataSourceClient createDataSourceClient(BaseConnectionParam baseConnectionParam, DbType dbType) {
        return new StarrocksDataSourceClient(baseConnectionParam, dbType);
    }
}
