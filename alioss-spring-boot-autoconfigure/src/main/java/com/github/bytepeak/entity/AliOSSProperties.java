package com.github.bytepeak.entity;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "aliyun.oss")
public class AliOSSProperties {
    private String endpoint;
    private String region;
    private String accessKeyId;
    private String secretAccessKey;
    private String securityToken;
    private String defaultBucket;
    private long defaultExpireSeconds = 3600L;
    private boolean autoCreateBucket = false;
}
