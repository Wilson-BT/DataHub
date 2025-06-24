
package com.dpline.datasource.ds.mysql;


import com.dpline.common.enums.DbType;
import com.dpline.datasource.BaseDataSourceParamDTO;
import lombok.Data;

@Data
public class MySQLDataSourceParamDTO extends BaseDataSourceParamDTO {

    @Override
    public String toString() {
        return "MySQLDataSourceParamDTO{"
                + "name='" + name + '\''
                + ", note='" + note + '\''
                + ", host='" + host + '\''
                + ", port=" + port
                + ", database='" + database + '\''
                + ", userName='" + userName + '\''
                + ", password='" + password + '\''
                + ", other='" + other + '\''
                + '}';
    }

    @Override
    public DbType getType() {
        return DbType.MYSQL;
    }
}
