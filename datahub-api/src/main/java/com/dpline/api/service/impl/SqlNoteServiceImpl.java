package com.dpline.api.service.impl;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.request.SaveSqlNoteRequest;
import com.dpline.api.service.SqlNoteService;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.Dto.SqlNoteDto;
import com.dpline.dao.entity.SqlNote;
import com.dpline.dao.mapper.SqlNoteMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * SQL笔记服务实现类
 */
@Service
public class SqlNoteServiceImpl implements SqlNoteService {
    
    private static final Logger logger = LoggerFactory.getLogger(SqlNoteServiceImpl.class);
    
    @Autowired
    private SqlNoteMapper sqlNoteMapper;
    
    @Override
    @Transactional
    public Result<Long> saveSqlNote(Long userId, SaveSqlNoteRequest request) {
        try {
            if (Asserts.isNull(userId)) {
                return Result.error(StatusEnum.USER_NOT_EXIST);
            }
            
            SqlNote sqlNote;
            
            if (request.getTabId() != null) {
                // 更新笔记
                sqlNote = sqlNoteMapper.selectByTabId(request.getTabId());
                if (sqlNote == null) {
                    return Result.error(StatusEnum.SQL_NOTE_NOT_EXIST);
                }
                
                // 更新字段
                sqlNote.setNoteName(request.getNoteName());
                sqlNote.setSqlContent(request.getSqlContent());
                sqlNote.setLimitNum(request.getLimitNum());
                
                sqlNoteMapper.updateById(sqlNote);
            } else {
                // 创建新笔记
                sqlNote = new SqlNote();
                sqlNote.setUserId(userId);
                sqlNote.setTabId(request.getTabId());
                sqlNote.setNoteName(request.getNoteName());
                sqlNote.setSqlContent(request.getSqlContent());
                sqlNote.setLimitNum(request.getLimitNum());
                
                sqlNoteMapper.insert(sqlNote);
            }
            
            return Result.success(sqlNote.getId());
        } catch (Exception e) {
            logger.error("保存SQL笔记失败", e);
            return Result.error(StatusEnum.INSERT_EXCEPTION);
        }
    }
    
    @Override
    public Result<SqlNoteDto> getSqlNote(String tabId) {
        try {
            if (Asserts.isNull(tabId)) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }
            
            SqlNote sqlNote = sqlNoteMapper.selectByTabId(tabId);
            if (sqlNote == null) {
                return Result.error(StatusEnum.SQL_NOTE_NOT_EXIST);
            }
            
            SqlNoteDto dto = new SqlNoteDto();
            BeanUtils.copyProperties(sqlNote, dto);
            
            return Result.success(dto);
        } catch (Exception e) {
            logger.error("获取SQL笔记失败", e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }
    
    @Override
    public Result<List<SqlNoteDto>> listUserSqlNotes(Long userId) {
        try {
            if (Asserts.isNull(userId)) {
                return Result.error(StatusEnum.USER_NOT_EXIST);
            }
            
            List<SqlNote> sqlNotes = sqlNoteMapper.selectByUserId(userId);
            List<SqlNoteDto> dtoList = sqlNotes.stream().map(note -> {
                SqlNoteDto dto = new SqlNoteDto();
                BeanUtils.copyProperties(note, dto);
                return dto;
            }).collect(Collectors.toList());
            
            return Result.success(dtoList);
        } catch (Exception e) {
            logger.error("获取用户SQL笔记列表失败", e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }
    
    @Override
    @Transactional
    public Result<Boolean> deleteSqlNote(String noteId) {
        try {
            if (Asserts.isNull(noteId)) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }
            
            SqlNote sqlNote = sqlNoteMapper.selectByTabId(noteId);
            if (sqlNote == null) {
                return Result.error(StatusEnum.SQL_NOTE_NOT_EXIST);
            }
            
            sqlNoteMapper.deleteById(noteId);
            return Result.success(true);
        } catch (Exception e) {
            logger.error("删除SQL笔记失败", e);
            return Result.error(StatusEnum.DELETE_EXCEPTION);
        }
    }
} 