package com.github.bytepeak.config;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.comm.SignVersion;
import com.github.bytepeak.entity.AliOSSProperties;
import com.github.bytepeak.helper.AliOSSHelper;
import com.github.bytepeak.helper.bucket.AliOSSBucketManager;
import com.github.bytepeak.helper.download.AliOSSDownloadManager;
import com.github.bytepeak.helper.presigned.AliOSSPresignedURLManager;
import com.github.bytepeak.helper.upload.AliOSSUploadManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AliOSSProperties.class)
public class AliOSSConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OSS aliOSSClient(AliOSSProperties aliOSSProperties){
        var clientConf = new ClientBuilderConfiguration();
        clientConf.setSignatureVersion(SignVersion.V4);

        var credProvider = (aliOSSProperties.getSecurityToken()==null || aliOSSProperties.getSecurityToken().isBlank())
                ? CredentialsProviderFactory.newDefaultCredentialProvider(
                aliOSSProperties.getAccessKeyId(),aliOSSProperties.getSecretAccessKey()
        ):CredentialsProviderFactory.newDefaultCredentialProvider(
                aliOSSProperties.getAccessKeyId(), aliOSSProperties.getSecretAccessKey(),aliOSSProperties.getSecurityToken()
        );

        return OSSClientBuilder.create()
                .endpoint(aliOSSProperties.getEndpoint())
                .credentialsProvider(credProvider)
                .clientConfiguration(clientConf)
                .region(aliOSSProperties.getRegion())
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public AliOSSBucketManager aliOSSBucketManager(OSS aliOSSClient){
        return new AliOSSBucketManager(aliOSSClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public AliOSSPresignedURLManager aliOSSPresignedURLManager(OSS aliOSSClient){
        return new AliOSSPresignedURLManager(aliOSSClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public AliOSSDownloadManager aliOSSDownloadManager(OSS aliOSSClient){
        return new AliOSSDownloadManager(aliOSSClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public AliOSSUploadManager aliOSSUploadManager(OSS aliOSSClient){
        return new AliOSSUploadManager(aliOSSClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public AliOSSHelper aliOSSHelper(
            AliOSSBucketManager aliOSSBucketManager,
            AliOSSPresignedURLManager aliOSSPresignedURLManager,
            AliOSSUploadManager aliOSSUploadManager,
            AliOSSDownloadManager aliOSSDownloadManager
    ){
        return new AliOSSHelper(aliOSSBucketManager,aliOSSPresignedURLManager,aliOSSUploadManager,aliOSSDownloadManager);
    }

}
