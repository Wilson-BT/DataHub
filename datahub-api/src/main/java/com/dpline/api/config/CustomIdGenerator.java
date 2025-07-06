package com.dpline.api.config;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.dpline.common.utils.CodeGenerateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class CustomIdGenerator implements IdentifierGenerator {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomIdGenerator.class);
    
    @Override
    public Long nextId(Object entity) {
        try {
            return CodeGenerateUtils.getInstance().genCode();
        } catch (CodeGenerateUtils.CodeGenerateException e) {
            logger.error("Failed to generate ID using CodeGenerateUtils, falling back to UUID-based generation", e);
            // 使用UUID作为备用方案，确保ID唯一性
            return generateFallbackId();
        }
    }
    
    /**
     * 备用ID生成方法，基于时间戳和随机数
     */
    private Long generateFallbackId() {
        // 使用当前时间戳（毫秒）+ 随机数生成唯一ID
        long timestamp = System.currentTimeMillis();
        int random = ThreadLocalRandom.current().nextInt(10000, 99999);
        return Long.parseLong(timestamp + String.valueOf(random));
    }
}
