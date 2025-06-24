package com.dpline.datasource.ds.mysql;


import com.dpline.datasource.BaseConnectionParam;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class MySQLConnectionParam extends BaseConnectionParam {
    @Override
    public String toString() {
        return "MySQLConnectionParam{"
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
