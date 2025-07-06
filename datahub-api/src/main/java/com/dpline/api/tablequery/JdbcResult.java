package com.dpline.api.tablequery;

import lombok.Data;

@Data
public class JdbcResult {
    // 是否是查询
    private boolean isQuery;

    // 查询结果
    private OriginResultSet originResultSet;

    // 更新条数
    private int updateCount;


}
