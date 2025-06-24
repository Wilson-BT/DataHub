package com.dpline.api.service.impl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.Callback;
import com.dpline.api.utils.PageRows;
import com.dpline.dao.entity.GenericModel;
import com.dpline.dao.mapper.GenericMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class GenericService<T extends GenericModel> {
    protected static final Logger logger = LoggerFactory.getLogger(GenericService.class);

    @Transactional
    public int insert(GenericMapper genericMapper, T data) throws ExecutionException {
        int result = 0;
        try {
            setDefault(data,true);
            result = genericMapper.insert(data);
        } catch (Exception e) {
            logger.error(StatusEnum.INSERT_EXCEPTION.getMsg(), e);
            throw new ExecutionException(StatusEnum.INSERT_EXCEPTION.getMsg(),e);
        }

        return result;
    }

    @Transactional
    public int insertBatch(GenericMapper genericMapper, List<T> datas) throws ExecutionException {
        int result = 0;
        try {
            if (datas != null) {
                for (T data : datas) {
                    setDefault(data, true);
                    int k = genericMapper.insert(data);
                    result = result + k;
                }
            }
        } catch (Exception e) {
            logger.error(StatusEnum.INSERT_EXCEPTION.getMsg(), e);
            throw new ExecutionException(StatusEnum.INSERT_EXCEPTION.getMsg(),e);
        }

        return result;
    }



    private void setDefault(T data,boolean isNew) {
        if (isNew){
            data.setCreateTime(new Date(System.currentTimeMillis()));
            data.setUpdateTime(new Date(System.currentTimeMillis()));
        } else {
            data.setUpdateTime(new Date(System.currentTimeMillis()));
        }
    }

    @Transactional
    public int update(GenericMapper<T> genericMapper, T data ) throws ExecutionException {
        int result = 0;
        try {
            setDefault(data,true);
            result = genericMapper.insert(data);
        } catch (Exception e) {
            logger.error(StatusEnum.INSERT_EXCEPTION.getMsg(), e);
            throw new ExecutionException(StatusEnum.INSERT_EXCEPTION.getMsg(),e);
        }

        return result;
    }

    @Transactional
    public int update(GenericMapper<T> genericMapper,T... datas) throws ExecutionException {
        int result = 0;
        if (datas != null) {
            try {
                for (T data : datas) {
                    setDefault(data, false);
                    if (SqlHelper.retBool(genericMapper.updateById(data))) {
                        result++;
                    }
                }
            } catch (Exception e) {
                logger.error(StatusEnum.UPDATE_EXCEPTION.getMsg(), e);
                throw new ExecutionException(StatusEnum.UPDATE_EXCEPTION.getMsg(),e);
            }
        }

        return result;
    }

    protected void executePagination(PageRows pageRows, Callback callback) throws ExecutionException {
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
}
