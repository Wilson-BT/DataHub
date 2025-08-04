package com.dpline.api.service;

import com.dpline.api.config.Result;
import com.dpline.dao.Dto.SqlNoteDto;
import com.dpline.dao.Dto.TabIdDatasourceDto;
import com.dpline.dao.entity.SqlNote;

import java.util.List;

/**
 * SQL笔记服务接口
 */
public interface SqlNoteService {

    
    /**
     * 获取SQL笔记详情
     *
     * @return 笔记详情
     */
    Result<SqlNoteDto> getSqlNote(String tabId);
    
    /**
     * 获取用户的SQL笔记列表
     *
     * @param userId 用户ID
     * @return 笔记列表
     */
    Result<List<SqlNoteDto>> listUserSqlNotes(Long dataSourceId, Long userId);
    
    /**
     * 删除SQL笔记
     *
     * @param noteId 笔记ID
     * @return 删除结果
     */
    Result<Boolean> deleteSqlNote(Long noteId);



    Result<Object> saveNotes(SqlNoteDto sqlNoteDto);

    Result<SqlNote> getLastSqlNote(Long dataSourceId, Long userId);

    Result<List<SqlNote>> getNotesByTabIds(TabIdDatasourceDto tabIdDatasourceDto, Long userId);
}