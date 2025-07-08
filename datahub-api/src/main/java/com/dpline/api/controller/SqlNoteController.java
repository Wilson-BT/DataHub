package com.dpline.api.controller;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.request.SaveSqlNoteRequest;
import com.dpline.api.service.SqlNoteService;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.Dto.SqlNoteDto;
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
     * @param request 保存请求
     * @return 保存结果
     */
    @PostMapping("/save")
    public Result<Long> saveSqlNote(@RequestBody SaveSqlNoteRequest request) {
        try {
            // 获取当前用户ID
            Long userId = ContextUtils.getUserId();
            if (Asserts.isNull(userId)) {
                return Result.error(StatusEnum.USER_NOT_EXIST);
            }
            
            // 参数校验
            if (Asserts.isNull(request.getNoteName()) || Asserts.isNull(request.getSqlContent())) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }
            
            return sqlNoteService.saveSqlNote(userId, request);
        } catch (Exception e) {
            logger.error("保存SQL笔记失败", e);
            return Result.error(StatusEnum.INSERT_EXCEPTION);
        }
    }
    
    /**
     * 获取SQL笔记详情
     *
     * @param id 笔记ID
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
    @GetMapping("/list")
    public Result<List<SqlNoteDto>> listUserSqlNotes() {
        try {
            // 获取当前用户ID
            Long userId = ContextUtils.getUserId();
            if (Asserts.isNull(userId)) {
                return Result.error(StatusEnum.USER_NOT_EXIST);
            }
            
            return sqlNoteService.listUserSqlNotes(userId);
        } catch (Exception e) {
            logger.error("获取用户SQL笔记列表失败", e);
            return Result.error(StatusEnum.SELECT_EXCEPTION);
        }
    }
    
    /**
     * 删除SQL笔记
     *
     * @param id 笔记ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteSqlNote(@PathVariable("id") Long id) {
        try {
            if (Asserts.isNull(id)) {
                return Result.error(StatusEnum.PARAM_ERROR);
            }
            
            return sqlNoteService.deleteSqlNote(id);
        } catch (Exception e) {
            logger.error("删除SQL笔记失败", e);
            return Result.error(StatusEnum.DELETE_EXCEPTION);
        }
    }
}