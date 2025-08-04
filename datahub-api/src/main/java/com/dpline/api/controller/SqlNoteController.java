package com.dpline.api.controller;

import com.dpline.api.aop.AccessLogAnnotation;
import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.SqlNoteService;
import com.dpline.common.utils.Asserts;
import com.dpline.common.utils.StringUtils;
import com.dpline.dao.Dto.SqlNoteDto;
import com.dpline.dao.Dto.TabIdDatasourceDto;
import com.dpline.dao.entity.SqlNote;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SQL笔记控制器
 */
@RestController
@RequestMapping("/sqlNote")
public class SqlNoteController {
    
    private static final Logger logger = LoggerFactory.getLogger(SqlNoteController.class);
    
    @Autowired
    private SqlNoteService sqlNoteService;

    /**
     * 保存SQL笔记
     *
     * @return 保存结果
     */
    @PostMapping("/save")
    @AccessLogAnnotation()
    public Result<Object> saveNotes(@RequestBody SqlNoteDto noteDto) {
        if (Asserts.isNull(noteDto.getDataSourceId()) || StringUtils.isBlank(noteDto.getTitle())) {
            return Result.error(StatusEnum.PARAM_ERROR);
        }
        return sqlNoteService.saveNotes(noteDto);
    }
    
    /**
     * 获取SQL笔记详情
     *
     * @return 笔记详情
     */
    @GetMapping("/getNote")
    public Result<SqlNoteDto> getSqlNote(@RequestParam("tabId") String tabId) {
        try {
            if (Asserts.isNull(tabId)) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }
            
            return sqlNoteService.getSqlNote(tabId);
        } catch (Exception e) {
            logger.error("获取SQL笔记失败", e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }
    
    /**
     * 获取当前用户的SQL笔记列表
     *
     * @return 笔记列表
     */
    @GetMapping("/getNoteHistory")
    public Result<List<SqlNoteDto>> listUserSqlNotes(@RequestParam("dataSourceId") Long dataSourceId) {
        try {
            // 获取当前用户ID
            Long userId = ContextUtils.getUserId();
            if (Asserts.isNull(userId)) {
                return Result.error(StatusEnum.USER_NOT_EXIST);
            }
            
            return sqlNoteService.listUserSqlNotes(dataSourceId,userId);
        } catch (Exception e) {
            logger.error("获取用户SQL笔记列表失败", e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }
    
    /**
     * 删除SQL笔记
     *
     * @return 删除结果
     */
    @PostMapping("/delete")
    public Result<Boolean> deleteSqlNote(@RequestParam("id") Long noteId) {
        try {
            if (Asserts.isNull(noteId)) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }

            return sqlNoteService.deleteSqlNote(noteId);
        } catch (Exception e) {
            logger.error("删除SQL笔记失败", e);
            return Result.error(StatusEnum.DELETE_EXCEPTION);
        }
    }

    @GetMapping("/getLatestNote")
    public Result<SqlNote> getLatestNote(@RequestParam("dataSourceId") Long dataSourceId) {
        try {
            if (Asserts.isNull(dataSourceId)) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }

            return sqlNoteService.getLastSqlNote(dataSourceId, ContextUtils.getUserId());
        } catch (Exception e) {
            logger.error("获取最近的内容失败", e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }

    @PostMapping("/getNotesByTabIds")
    @AccessLogAnnotation()
    public Result<List<SqlNote>> getNotesByTabIds(@RequestBody TabIdDatasourceDto tabIdDatasourceDto) {
        try {
            if (Asserts.isNull(tabIdDatasourceDto.getDataSourceId())) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }
            return sqlNoteService.getNotesByTabIds(tabIdDatasourceDto, ContextUtils.getUserId());
        } catch (Exception e) {
            logger.error("根据tabIds获取笔记失败", e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }


}