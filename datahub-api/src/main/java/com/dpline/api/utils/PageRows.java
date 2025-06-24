package com.dpline.api.utils;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PageRows {

    /**
     * 页码
     */
    Integer pageNo;

    /**
     * 页大小
     */
    Integer pageSize;

    /**
     * 总数
     */
    Integer total;

    /**
     * 当前数据
     */
    List<Object> list;
}
