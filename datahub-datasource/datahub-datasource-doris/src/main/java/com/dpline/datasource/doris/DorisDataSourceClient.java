package com.dpline.datasource.doris;


import com.dpline.common.enums.DbType;
import com.dpline.datasource.BaseConnectionParam;
import com.dpline.datasource.CommonDataSourceClient;

public class DorisDataSourceClient extends CommonDataSourceClient {

    public DorisDataSourceClient(BaseConnectionParam baseConnectionParam, DbType dbType) {
        super(baseConnectionParam, dbType);
    }

}
