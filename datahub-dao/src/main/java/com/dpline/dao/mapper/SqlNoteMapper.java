package com.dpline.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dpline.dao.Dto.SqlNoteDto;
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
    List<SqlNote> selectByUserId(@Param("dataSourceId")Long dataSourceId, @Param("userId") Long userId);

    SqlNote selectByTabId(@Param("tabId") String tabId);

    /**
     * 插入笔记
     *
     * @param sqlNote 笔记对象
     * @return 影响的行数
     */
    int insert(SqlNote sqlNote);
    
    /**
     * 删除笔记
     *
     * @param tabId 笔记ID
     * @return 影响的行数
     */
    int deleteByTabId(@Param("tabId") String tabId);

    SqlNote getLastSqlNote(@Param("dataSourceId") Long dataSourceId,
                              @Param("userId") Long userId);

    List<SqlNote> selectByTabIdAndDataSource(@Param("tabIds") List<String> tabId,
                                    @Param("dataSourceId") Long dataSourceId,
                                    @Param("userId") Long userId);
}