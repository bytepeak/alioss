package com.github.bytepeak.helper.bucket;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.Bucket;
import com.aliyun.oss.model.BucketInfo;
import com.aliyun.oss.model.CreateBucketRequest;
import com.aliyun.oss.model.VoidResult;
import com.github.bytepeak.exception.AliOSSException;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class AliOSSBucketManager {
    private final OSS aliOSSClient;
    // 创建 bucket 这个还有问题
    public String creatBucket(String bucketName){
        try {
            // 创建CreateBucketRequest对象。
            CreateBucketRequest createBucketRequest = new CreateBucketRequest(bucketName);

            // 如果创建存储空间的同时需要指定存储类型、存储空间的读写权限、数据容灾类型, 请参考如下代码。
            // 此处以设置存储空间的存储类型为标准存储为例介绍。
            //createBucketRequest.setStorageClass(StorageClass.Standard);
            // 数据容灾类型默认为本地冗余存储，即DataRedundancyType.LRS。如果需要设置数据容灾类型为同城冗余存储，请设置为DataRedundancyType.ZRS。
            //createBucketRequest.setDataRedundancyType(DataRedundancyType.ZRS);
            // 设置存储空间读写权限为公共读，默认为私有。
            //createBucketRequest.setCannedACL(CannedAccessControlList.PublicRead);

            // 在支持资源组的地域创建Bucket时，您可以为Bucket配置资源组。
            //createBucketRequest.setResourceGroupId(rsId);

            // 创建存储空间。
            Bucket bucket = aliOSSClient.createBucket(createBucketRequest);
            return bucket.getName();
        } catch (OSSException oe) {
            System.out.println("Caught an OSSException, which means your request made it to OSS, "
                    + "but was rejected with an error response for some reason.");
            System.out.println("Error Message:" + oe.getErrorMessage());
            System.out.println("Error Code:" + oe.getErrorCode());
            System.out.println("Request ID:" + oe.getRequestId());
            System.out.println("Host ID:" + oe.getHostId());
            throw new AliOSSException(oe.getMessage());
        } catch (ClientException ce) {
            System.out.println("Caught an ClientException, which means the client encountered "
                    + "a serious internal problem while trying to communicate with OSS, "
                    + "such as not being able to access the network.");
            System.out.println("Error Message:" + ce.getMessage());
            throw new AliOSSException(ce.getMessage());
        }

    }

    // 列举这个没毛病
    public List<Bucket> bucketList (){
        // 列举当前账号所有地域下的存储空间。
        return aliOSSClient.listBuckets();
    }

    // 列举所有 bucketName
    public List<String> bucketNameList(){
        List<Bucket> buckets = aliOSSClient.listBuckets();
        if (buckets == null) {
            return List.of(); // 返回空列表
        }

        return buckets.stream()
                .filter(bucket -> bucket != null) // 过滤掉 null 元素，防止 NPE
                .map(Bucket::getName)             // 提取 name 属性
                .filter(name -> name != null)     // 过滤掉 null 名称
                .collect(Collectors.toList());    // 收集为 List
    }

    // 判断bucket是否存在
    public boolean doesBucketExist(String bucketName){
        // 直接使用官方文档的方式
        return aliOSSClient.doesBucketExist(bucketName);
    }

    // 自定义的方式
    public boolean newDoesBucketExist(String bucketName){
        List<String> bucketNames = bucketNameList();
        return bucketNames
                .stream()
                .anyMatch(name -> name.equalsIgnoreCase(bucketName));
    }

    // Bucket所在地域
    public String getBucketLocation(String bucketName){
        return aliOSSClient.getBucketLocation(bucketName);
    }

    public BucketInfo getBucketInfo(String bucketName){
        return aliOSSClient.getBucketInfo(bucketName);
    }

    public VoidResult delBucket(String bucketName){
        try{
            return aliOSSClient.deleteBucket(bucketName);
        }catch (OSSException oe ){
            System.out.println("===>"+oe.getMessage());
            throw new AliOSSException(oe.getErrorCode());
            // oe.getEC().equals("0003-00000801") 表明存在这个名称的bucket,但是不是你的，没有权限删除，[ErrorCode]: UserDisable
            // oe.getEC().equals("0015-00000101") 表明这个不存在，[ErrorCode]: NoSuchBucket
        }
    }






    // 判断 bucket 是否存在
    public boolean bucketIsExists(String bucketName){
        return aliOSSClient.doesBucketExist(bucketName);
    }
}
