package com.dpline.api.utils;

import com.dpline.api.enums.StatusEnum;
import com.dpline.api.service.Callback;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ServiceUtil {

    private static Logger logger =  LoggerFactory.getLogger(ServiceUtil.class);

    public static void executePagination(PageRows pageRows, Callback callback) throws ExecutionException {
        try {
            PageInfo pageResult = PageHelper.startPage(pageRows.getPageNo(), pageRows.getPageSize()).doSelectPageInfo(() -> callback.execute());
            pageRows.setTotal((int) pageResult.getTotal());
            pageRows.setList(pageResult.getList());
        } catch (Exception e) {
            logger.error(StatusEnum.SELECT_EXCEPTION.getMsg(), e);
            throw new ExecutionException(StatusEnum.SELECT_EXCEPTION.getMsg(),e);
        } finally {
            PageHelper.clearPage();
        }
    }

    public static PageRows pageHelper(List list, Integer pageNum, Integer pageSize) {
        PageRows pageRows = PageRows.builder()
                .pageNo(pageNum)
                .pageSize(pageSize)
                .build();
        int total = list.size();
        pageRows.setTotal(total);
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);
        if (startIndex > endIndex) {
            pageRows.setList(new ArrayList<>());
        } else {
            pageRows.setList(list.subList(startIndex, endIndex));
        }
        return pageRows;
    }
}
