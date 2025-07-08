package com.dpline.api.service;

import com.dpline.api.request.SaveSqlNoteRequest;
import com.dpline.api.config.Result;
import com.dpline.dao.Dto.SqlNoteDto;

import java.util.List;

/**
 * SQL笔记服务接口
 */
public interface SqlNoteService {
    
    /**
     * 保存SQL笔记（新建或更新）
     *
     * @param userId 用户ID
     * @param request 保存请求
     * @return 保存结果，包含笔记ID
     */
    Result<Long> saveSqlNote(Long userId, SaveSqlNoteRequest request);
    
    /**
     * 获取SQL笔记详情
     *
     * @param noteId 笔记ID
     * @return 笔记详情
     */
    Result<SqlNoteDto> getSqlNote(String tabId);
    
    /**
     * 获取用户的SQL笔记列表
     *
     * @param userId 用户ID
     * @return 笔记列表
     */
    Result<List<SqlNoteDto>> listUserSqlNotes(Long userId);
    
    /**
     * 删除SQL笔记
     *
     * @param noteId 笔记ID
     * @return 删除结果
     */
    Result<Boolean> deleteSqlNote(String tabId);
} 