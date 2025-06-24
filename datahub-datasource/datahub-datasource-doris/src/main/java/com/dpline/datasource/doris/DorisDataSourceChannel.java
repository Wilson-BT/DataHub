package com.dpline.datasource.doris;


import com.dpline.common.enums.DbType;
import com.dpline.datasource.BaseConnectionParam;
import com.dpline.datasource.DataSourceChannel;
import com.dpline.datasource.DataSourceClient;

public class DorisDataSourceChannel implements DataSourceChannel {

    @Override
    public DataSourceClient createDataSourceClient(BaseConnectionParam baseConnectionParam, DbType dbType) {
        return new DorisDataSourceClient(baseConnectionParam, dbType);
    }
}
