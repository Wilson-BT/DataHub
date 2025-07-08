package com.dpline.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dpline.dao.entity.SqlNote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * SQL笔记Mapper接口
 */
@Mapper
public interface SqlNoteMapper extends BaseMapper<SqlNote> {
    
    /**
     * 根据用户ID查询笔记列表
     *
     * @param userId 用户ID
     * @return 笔记列表
     */
    List<SqlNote> selectByUserId(@Param("userId") Long userId);

    SqlNote selectByTabId(@Param("tabId") String tabId);
    
    /**
     * 根据ID查询笔记
     *
     * @param id 笔记ID
     * @return 笔记对象
     */
    SqlNote selectById(@Param("id") Long id);
    
    /**
     * 插入笔记
     *
     * @param sqlNote 笔记对象
     * @return 影响的行数
     */
    int insert(SqlNote sqlNote);
    
    /**
     * 更新笔记
     *
     * @param sqlNote 笔记对象
     * @return 影响的行数
     */
    int updateById(SqlNote sqlNote);
    
    /**
     * 删除笔记
     *
     * @param id 笔记ID
     * @return 影响的行数
     */
    int deleteById(@Param("id") Long id);
} 