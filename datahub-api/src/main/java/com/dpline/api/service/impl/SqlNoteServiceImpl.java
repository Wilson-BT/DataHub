package com.dpline.api.service.impl;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.SqlNoteService;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.Dto.SqlNoteDto;
import com.dpline.dao.Dto.TabIdDatasourceDto;
import com.dpline.dao.entity.SqlNote;
import com.dpline.dao.mapper.SqlNoteMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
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
    public Result<List<SqlNoteDto>> listUserSqlNotes(Long dataSourceId, Long userId) {
        try {
            if (Asserts.isNull(userId)) {
                return Result.error(StatusEnum.USER_NOT_EXIST);
            }
            if (Asserts.isNull(dataSourceId)) {
                return Result.error(StatusEnum.DATASOURCE_NOT_EXIST);
            }
            List<SqlNote> sqlNotes = sqlNoteMapper.selectByUserId(dataSourceId, userId);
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

//    @Override
//    public Result<Boolean> deleteSqlNote(Long tabId) {
//
//
//        return null;
//    }

//    @Override
//    public Result<List<SqlNoteDto>> listUserSqlNotes(Long userId) {
//        try {
//            if (Asserts.isNull(userId)) {
//                return Result.error(StatusEnum.USER_NOT_EXIST);
//            }
//
//            List<SqlNote> sqlNotes = sqlNoteMapper.selectByUserId(userId);
//            List<SqlNoteDto> dtoList = sqlNotes.stream().map(note -> {
//                SqlNoteDto dto = new SqlNoteDto();
//                BeanUtils.copyProperties(note, dto);
//                return dto;
//            }).collect(Collectors.toList());
//
//            return Result.success(dtoList);
//        } catch (Exception e) {
//            logger.error("获取用户SQL笔记列表失败", e);
//            return Result.error(StatusEnum.SELECT_EXCEPTION);
//        }
//    }

    @Override
    @Transactional
    public Result<Boolean> deleteSqlNote(Long noteId) {
        try {
            if (Asserts.isNull(noteId)) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }

            SqlNote sqlNote = sqlNoteMapper.selectById(noteId);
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

    @Override
    @Transactional
    public Result<Object> saveNotes(SqlNoteDto sqlNoteDto) {
        try {
            // 先根据sqlNoteDto的tabId查询是否已经存在，存在的话，就用update，不存在就直接插入
            SqlNote sqlNote = sqlNoteMapper.selectByTabId(sqlNoteDto.getTabId());
            // 然后再根据名称查询
            if (Asserts.isNull(sqlNote)) {
                sqlNote = new SqlNote();
                sqlNote.setTitle(sqlNoteDto.getTitle());
                sqlNote.setContent(sqlNoteDto.getContent());
                sqlNote.setDataSourceId(sqlNoteDto.getDataSourceId());
                sqlNote.setUserId(ContextUtils.getUserId());
                sqlNote.setTabId(sqlNoteDto.getTabId());
                return Result.success(sqlNoteMapper.insert(sqlNote));
            }
            sqlNote.setTitle(sqlNoteDto.getTitle());
            sqlNote.setContent(sqlNoteDto.getContent());
            sqlNote.setDataSourceId(sqlNoteDto.getDataSourceId());
            sqlNote.setUserId(ContextUtils.getUserId());
            sqlNote.setUpdateTime(new Date());
            return Result.success(sqlNoteMapper.updateById(sqlNote));
        } catch (Exception e) {
            logger.error("保存SQL笔记失败", e);
            return Result.error(StatusEnum.INSERT_EXCEPTION);
        }
    }

    @Override
    public Result<SqlNote> getLastSqlNote(Long dataSourceId, Long userId) {
        SqlNote lastSqlNote = sqlNoteMapper.getLastSqlNote(dataSourceId, userId);
        return Result.success(lastSqlNote);
    }

    @Override
    public Result<List<SqlNote>> getNotesByTabIds(TabIdDatasourceDto tabIdDatasourceDto, Long userId) {
        return Result.success(sqlNoteMapper.selectByTabIdAndDataSource(tabIdDatasourceDto.getTabIds(), tabIdDatasourceDto.getDataSourceId(), userId));
    }
} 