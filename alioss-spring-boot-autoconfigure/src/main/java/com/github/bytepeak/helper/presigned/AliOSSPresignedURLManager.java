package com.github.bytepeak.helper.presigned;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.github.bytepeak.entity.AliOSSPreSignedUrlType;
import com.github.bytepeak.exception.AliOSSException;
import lombok.Data;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;

import java.time.Instant;
import java.util.Date;

@Slf4j
@Data
public class AliOSSPresignedURLManager {

    private final OSS aliOSSClient;

    /**
     * 生成预签名 URL
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @param type       类型 (UPLOAD/DOWNLOAD)
     * @param expireSec  过期秒数
     * @return 预签名 URL
     */
    private String generatePreSignedUrl(@NonNull String bucketName,
                                        @NonNull String objectName,
                                        @NonNull AliOSSPreSignedUrlType type,
                                        long expireSec) {
        // 1. 校验参数
        //AliyunOSSUtils.validateBucketName(bucketName);
        if (objectName == null || objectName.isBlank()) {
            throw new IllegalArgumentException("objectName 不能为空");
        }

        // 2. 计算过期时间
        Date expiration = Date.from(Instant.now().plusSeconds(expireSec));

        // 3. 获取 Content-Type
        String contentType = MediaTypeFactory
                .getMediaType(objectName)
                .orElse(MediaType.APPLICATION_OCTET_STREAM)
                .toString();

        // 4. 创建请求并配置
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(
                bucketName, objectName, type.getHttpMethod());

        // 委托给枚举处理差异化配置
        type.configureRequest(request, objectName, expiration, contentType);

        // 5. 生成 URL
        try {
            String signedUrl = aliOSSClient.generatePresignedUrl(request).toString();
            log.info("生成 {} 预签名 URL ： {}", type.getHttpMethod(), signedUrl);
            return signedUrl;
        } catch (Exception e) {
            log.error("生成预签名 URL 失败，bucketName = {} , objectName = {} , type = {}", bucketName, objectName, type, e);
            throw new AliOSSException("生成预签名 URL 失败", e);
        }
    }

    public String generatePreSignedDownloadUrl(String bucketName,
                                               String objectName,
                                               long expireSec) {
        return this.generatePreSignedUrl(
                bucketName, objectName, AliOSSPreSignedUrlType.DOWNLOAD, expireSec);
    }

    public String generatePreSignedUploadUrl(String bucketName,
                                             String objectName,
                                             long expireSec) {
        return this.generatePreSignedUrl(
                bucketName, objectName, AliOSSPreSignedUrlType.UPLOAD, expireSec);
    }
}
