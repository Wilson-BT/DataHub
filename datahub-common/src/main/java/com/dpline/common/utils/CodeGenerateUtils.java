package com.dpline.common.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;

/**
 *  Rewriting based on Twitter snowflake algorithm
 */
public class CodeGenerateUtils {
    // start timestamp
    private static final long START_TIMESTAMP = 1609430400000L; //2021-01-01 00:00:00
    // Each machine generates 32 in the same millisecond
    private static final long LOW_DIGIT_BIT = 5L;
    private static final long MIDDLE_BIT = 2L;
    private static final long MAX_LOW_DIGIT = ~(-1L << LOW_DIGIT_BIT);
    // The displacement to the left
    private static final long MIDDLE_LEFT = LOW_DIGIT_BIT;
    private static final long HIGH_DIGIT_LEFT = LOW_DIGIT_BIT + MIDDLE_BIT;
    private final long machineHash;
    private long lowDigit = 0L;
    private long recordMillisecond = -1L;

    private CodeGenerateUtils() throws CodeGenerateException {
        try {
            this.machineHash = Math.abs(Objects.hash(InetAddress.getLocalHost().getHostName())) % (2 << (MIDDLE_BIT - 1));
        } catch (UnknownHostException e) {
            throw new CodeGenerateException(e.getMessage());
        }
    }

    private static volatile CodeGenerateUtils instance = null;

    public static CodeGenerateUtils getInstance() throws CodeGenerateException {
        if (instance == null) {
            synchronized (CodeGenerateUtils.class) {
                if (instance == null) {
                    instance = new CodeGenerateUtils();
                }
            }
        }
        return instance;
    }

    /**
     * 生成基于雪花算法的分布式唯一ID
     *
     * ID结构组成：
     * | 符号位(1bit) | 时间戳(41bit) | 机器标识(2bit) | 序列号(5bit) |
     * 生成规则：
     * - 41位时间戳（毫秒级）
     * - 2位机器标识（支持最大4台机器）
     * - 5位序列号（每毫秒最大生成32个ID）
     *
     * @return 返回64位long类型唯一ID
     * @throws CodeGenerateException 当时钟回拨超过5ms时抛出异常
     */
    public synchronized long genCode() throws CodeGenerateException {
        long nowMillisecond = System.currentTimeMillis();

        // 处理时钟回拨问题（服务器时间倒退）
        if (nowMillisecond < recordMillisecond) {
            long waitTime = recordMillisecond - nowMillisecond;
            // 如果回拨超过5ms，直接抛出异常防止ID冲突
            if (waitTime > 5) {
                throw new CodeGenerateException("Clock moved backwards, refused to generate id for " + waitTime + " milliseconds");
            }
            // 等待时间追上当前时间戳
            while (nowMillisecond <= recordMillisecond) {
                nowMillisecond = System.currentTimeMillis();
            }
        }

        // 同一时间戳内序列号递增
        if (nowMillisecond == recordMillisecond) {
            lowDigit = (lowDigit + 1) & MAX_LOW_DIGIT;
            // 当前毫秒序列号已用尽
            if (lowDigit == 0L) {
                // 等待到下一毫秒
                while (nowMillisecond <= recordMillisecond) {
                    nowMillisecond = System.currentTimeMillis();
                }
            }
        } else {
            // 新时间戳重置序列号
            lowDigit = 0L;
        }

        recordMillisecond = nowMillisecond;

        // 组装最终ID：
        // 1. 时间戳差值左移2+5=7位
        // 2. 机器标识左移5位
        // 3. 最后拼接序列号
        return (nowMillisecond - START_TIMESTAMP) << HIGH_DIGIT_LEFT
                | machineHash << MIDDLE_LEFT
                | lowDigit;
    }
    public static class CodeGenerateException extends Exception {
        public CodeGenerateException(String message) {
            super(message);
        }
    }
}
