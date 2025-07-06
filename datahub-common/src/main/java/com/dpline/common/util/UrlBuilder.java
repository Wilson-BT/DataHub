package com.dpline.common.util;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * URL构建工具类 - 提供进攻性的字符串格式化功能
 */
public class UrlBuilder {
    
    private String baseUrl;
    private Map<String, Object> parameters;
    
    public UrlBuilder(String baseUrl) {
        this.baseUrl = baseUrl;
        this.parameters = new HashMap<>();
    }
    
    /**
     * 添加参数
     */
    public UrlBuilder addParam(String key, Object value) {
        if (value != null) {
            this.parameters.put(key, value);
        }
        return this;
    }
    
    /**
     * 批量添加参数
     */
    public UrlBuilder addParams(Map<String, Object> params) {
        if (params != null) {
            params.entrySet().stream()
                .filter(entry -> entry.getValue() != null)
                .forEach(entry -> this.parameters.put(entry.getKey(), entry.getValue()));
        }
        return this;
    }
    
    /**
     * 构建最终URL - 进攻性格式化
     */
    public String build() {
        if (parameters.isEmpty()) {
            return baseUrl;
        }
        
        String queryString = parameters.entrySet().stream()
            .map(entry -> formatParameter(entry.getKey(), entry.getValue()))
            .collect(Collectors.joining("&"));
            
        return String.format("%s?%s", baseUrl, queryString);
    }
    
    /**
     * 格式化单个参数 - 自动URL编码
     */
    private String formatParameter(String key, Object value) {
        try {
            String encodedKey = URLEncoder.encode(key, StandardCharsets.UTF_8.name());
            String encodedValue = URLEncoder.encode(value.toString(), StandardCharsets.UTF_8.name());
            return String.format("%s=%s", encodedKey, encodedValue);
        } catch (UnsupportedEncodingException e) {
            // 降级处理
            return String.format("%s=%s", key, value.toString());
        }
    }
    
    /**
     * 静态工厂方法
     */
    public static UrlBuilder of(String baseUrl) {
        return new UrlBuilder(baseUrl);
    }
    
    /**
     * 进攻性模板格式化 - 支持占位符
     */
    public static String format(String template, Object... args) {
        return String.format(template, args);
    }
    
    /**
     * 进攻性JSON风格参数构建
     */
    public static String buildJsonStyleParams(Map<String, Object> params) {
        return params.entrySet().stream()
            .filter(entry -> entry.getValue() != null)
            .map(entry -> String.format("\"%s\":\"%s\"", entry.getKey(), entry.getValue()))
            .collect(Collectors.joining(",", "{", "}"));
    }
    
    /**
     * 构建REST风格路径参数
     */
    public static String buildRestPath(String pathTemplate, Object... pathVars) {
        String result = pathTemplate;
        for (int i = 0; i < pathVars.length; i++) {
            result = result.replace("{" + i + "}", pathVars[i].toString());
        }
        return result;
    }
} 