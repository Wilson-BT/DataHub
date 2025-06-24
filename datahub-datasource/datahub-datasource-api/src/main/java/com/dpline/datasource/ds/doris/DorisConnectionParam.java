package com.dpline.datasource.ds.doris;


import com.dpline.datasource.BaseConnectionParam;

public class DorisConnectionParam extends BaseConnectionParam {
    @Override
    public String toString() {
        return "DorisConnectionParam{"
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
