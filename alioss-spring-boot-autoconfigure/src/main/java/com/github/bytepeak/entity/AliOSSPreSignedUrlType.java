package com.github.bytepeak.entity;

import com.aliyun.oss.HttpMethod;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public enum AliOSSPreSignedUrlType {

    /**
     * 上传类型：对应 PUT 方法
     */
    UPLOAD(HttpMethod.PUT) {
        @Override
        public void configureRequest(GeneratePresignedUrlRequest request, String objectName, Date expiration, String contentType) {
            request.setContentType(contentType);
            request.setExpiration(expiration);
        }
    },

    /**
     * 下载类型：对应 GET 方法
     */
    DOWNLOAD(HttpMethod.GET) {
        @Override
        public void configureRequest(GeneratePresignedUrlRequest request, String objectName, Date expiration, String contentType) {
            try {
                // 设置下载行为（强制下载而非预览）及文件名
                String encodedName = URLEncoder.encode(objectName, StandardCharsets.UTF_8.name());
                request.getResponseHeaders().setContentDisposition("attachment;filename=" + encodedName);
            } catch (Exception e) {
                throw new IllegalArgumentException("文件名编码失败", e);
            }
            request.setExpiration(expiration);
        }
    };

    private final HttpMethod httpMethod;

    AliOSSPreSignedUrlType(HttpMethod httpMethod) {
        this.httpMethod = httpMethod;
    }

    /**
     * 获取对应的 HTTP 方法
     *
     * @return HttpMethod
     */
    public HttpMethod getHttpMethod() {
        return httpMethod;
    }

    /**
     * 配置预签名请求的具体逻辑
     * 由各个枚举实例具体实现
     *
     * @param request     OSS 预签名请求对象
     * @param objectName  对象名称
     * @param expiration  过期时间
     * @param contentType 内容类型
     */
    public abstract void configureRequest(GeneratePresignedUrlRequest request, String objectName, Date expiration, String contentType);

    /**
     * 根据字符串类型获取枚举实例
     *
     * @param type 类型字符串 (UPLOAD/DOWNLOAD)
     * @return 对应的枚举实例
     * @throws IllegalArgumentException 如果类型不匹配
     */
    public static AliOSSPreSignedUrlType fromType(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("类型不能为空");
        }
        try {
            return AliOSSPreSignedUrlType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("不支持的类型: " + type);
        }
    }
}