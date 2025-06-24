package com.dpline.datasource.starrocks;

import com.dpline.common.enums.DbType;
import com.dpline.datasource.BaseConnectionParam;
import com.dpline.datasource.CommonDataSourceClient;

public class StarrocksDataSourceClient extends CommonDataSourceClient {

    public StarrocksDataSourceClient(BaseConnectionParam baseConnectionParam, DbType dbType) {
        super(baseConnectionParam, dbType);
    }

}
