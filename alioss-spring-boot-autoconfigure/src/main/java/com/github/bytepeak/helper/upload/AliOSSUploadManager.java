package com.github.bytepeak.helper.upload;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.github.bytepeak.exception.AliOSSException;
import com.github.bytepeak.helper.utils.AliOSSUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * 文件上传 - 简单上传
 */
@Data
@Slf4j
public class AliOSSUploadManager {

    private final OSS aliOSSClient;


    // 上传字符串
    public void uploadStr(String bucketName, String objectName, String content) {
        AliOSSUtils.validateBucketName(bucketName);

        try {
            PutObjectRequest putObjectRequest =
                    new PutObjectRequest(bucketName, objectName, new ByteArrayInputStream(content.getBytes()));
            PutObjectResult result = aliOSSClient.putObject(putObjectRequest);

        } catch (OSSException oe) {
            throw new AliOSSException(oe.getErrorCode());
        } catch (ClientException ce) {
            throw new AliOSSException(ce.getErrorCode());
        }
    }

    // 上传 byte 数组
    public void uploadBytes(String bucketName, String objectName, byte[] content) {
        try {
            PutObjectRequest putObjectRequest =
                    new PutObjectRequest(bucketName, objectName, new ByteArrayInputStream(content));
            PutObjectResult result = aliOSSClient.putObject(putObjectRequest);

        } catch (OSSException oe) {
            throw new AliOSSException(oe.getErrorCode());
        } catch (ClientException ce) {
            throw new AliOSSException(ce.getErrorCode());
        }
    }

    // 上传网络流
    public void uploadURLStream(String bucketName, String objectName, String url) {
        try {
            InputStream inputStream = new URL(url).openStream();
            // 创建PutObjectRequest对象。
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, inputStream);
            // 创建PutObject请求。
            PutObjectResult result = aliOSSClient.putObject(putObjectRequest);

        } catch (OSSException oe) {
            throw new AliOSSException(oe.getErrorCode());
        } catch (ClientException ce) {
            throw new AliOSSException(ce.getErrorCode());
        } catch (MalformedURLException e) {
            throw new AliOSSException(e);
        } catch (IOException e) {
            throw new AliOSSException(e);
        }
    }

    // 上传文件流
    public void uploadFileStream(String bucketName, String objectName, String filePath) {
        try {

            InputStream inputStream = new FileInputStream(filePath);
            // 创建PutObjectRequest对象。
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, inputStream);
            // 创建PutObject请求。
            PutObjectResult result = aliOSSClient.putObject(putObjectRequest);

        } catch (OSSException oe) {
            throw new AliOSSException(oe.getErrorCode());
        } catch (ClientException ce) {
            throw new AliOSSException(ce.getErrorCode());
        } catch (FileNotFoundException e) {
            throw new AliOSSException(e);
        }
    }

    // 上传文件
    public void uploadFile(String bucketName, String objectName, String filePath) {
        try {
            // 创建PutObjectRequest对象。
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, new File(filePath));
            // 如果需要上传时设置存储类型和访问权限，请参考以下示例代码。
            // ObjectMetadata metadata = new ObjectMetadata();
            // metadata.setHeader(OSSHeaders.OSS_STORAGE_CLASS, StorageClass.Standard.toString());
            // metadata.setObjectAcl(CannedAccessControlList.Private);
            // putObjectRequest.setMetadata(metadata);

            // 上传文件。
            PutObjectResult result = aliOSSClient.putObject(putObjectRequest);

        } catch (OSSException oe) {
            throw new AliOSSException(oe.getErrorCode());
        } catch (ClientException ce) {
            throw new AliOSSException(ce.getErrorCode());
        }
    }

//    // 有一个需求：期望直接上传后获取到下载连接，但是感觉放在这里不合适
//    public String simpleUpload(String bucketName, String objectName, long expireSec, ByteArrayInputStream bais) {
//        String downPreSignedURL = null;
//        try {
//            // 使用工具类校验Bucket名称
//            AliOSSUtils.validateBucketName(bucketName);
//
//            PutObjectRequest putObjectRequest = new PutObjectRequest(
//                    bucketName, objectName, bais
//            );
//
//            PutObjectResult result = aliOSSClient.putObject(putObjectRequest);
//
//            if (result != null && result.getETag() != null) {
//                // 生成下载的预签名 URL 地址
//                downPreSignedURL = presignedURLManager.generatePreSignedDownloadUrl(bucketName, objectName, expireSec);
//            }
//        } catch (Exception e) {
//            log.error("生成下载预签名 URL 失败,bucketName = {},objectName = {}", bucketName, objectName);
//            throw new AliOSSException("生成下载预签名 URL 失败", e);
//        }
//        return downPreSignedURL;
//    }

}
