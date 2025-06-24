package com.dpline.datasource.ds.starrocks;


import com.dpline.datasource.BaseConnectionParam;

public class StarrocksConnectionParam extends BaseConnectionParam {
    @Override
    public String toString() {
        return "StarrocksConnectionParam{"
                + "userName='" + userName + '\''
                + ", password='" + password + '\''
                + ", address='" + address + '\''
                + ", database='" + database + '\''
                + ", jdbcUrl='" + jdbcUrl + '\''
                + ", driverLocation='" + driverLocation + '\''
                + ", driverClassName='" + driverClassName + '\''
                + ", validationQuery='" + validationQuery + '\''
                + ", other='" + other + '\''
                + '}';
    }
}
