package com.github.bytepeak.helper;

import com.aliyun.oss.model.Bucket;
import com.aliyun.oss.model.BucketInfo;
import com.aliyun.oss.model.VoidResult;
import com.github.bytepeak.helper.bucket.AliOSSBucketManager;
import com.github.bytepeak.helper.download.AliOSSDownloadManager;
import com.github.bytepeak.helper.presigned.AliOSSPresignedURLManager;
import com.github.bytepeak.helper.upload.AliOSSUploadManager;
import lombok.Data;

import java.util.List;

/**
 * AliOSSHelper : 作为门面对外暴露。
 * */
@Data
public class AliOSSHelper {
    private final AliOSSBucketManager aliOSSBucketManager;
    private final AliOSSPresignedURLManager aliOSSPresignedURLManager;
    private final AliOSSUploadManager aliOSSUploadManager;
    private final AliOSSDownloadManager aliOSSDownloadManager;
    // 指定 bucket 名称，创建 bucket .
    public String creatBucket(String bucketName) {
        return aliOSSBucketManager.creatBucket(bucketName);
    }

    public List<Bucket> buckets() {
        return aliOSSBucketManager.bucketList();
    }

    public List<String> bucketNames() {
        return aliOSSBucketManager.bucketNameList();
    }

    // 判断bucket是否存在
    public boolean doesBucketExist(String bucketName){
        return aliOSSBucketManager.doesBucketExist(bucketName);
    }

    // 自定义的方式
    public boolean newDoesBucketExist(String bucketName){
        return aliOSSBucketManager.newDoesBucketExist(bucketName);
    }

    public String getBucketLocation(String bucketName){
        return aliOSSBucketManager.getBucketLocation(bucketName);
    }

    public BucketInfo getBucketInfo(String bucketName){
        return aliOSSBucketManager.getBucketInfo(bucketName);
    }

    public VoidResult delBucket(String bucketName){
        return aliOSSBucketManager.delBucket(bucketName);
    }

    public String generateDownloadURLString(
           String bucketName,
           String objectName,
           long expireSec
    ){
        return aliOSSPresignedURLManager.generatePreSignedDownloadUrl(bucketName,objectName,expireSec);
    }

    public String generateUploadURLString(
            String bucketName,
            String objectName,
            long expireSec
    ){
        return aliOSSPresignedURLManager.generatePreSignedUploadUrl(
                bucketName,objectName,expireSec);
    }
}
