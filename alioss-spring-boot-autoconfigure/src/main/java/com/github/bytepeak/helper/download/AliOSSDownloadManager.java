package com.github.bytepeak.helper.download;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.*;
import com.github.bytepeak.exception.AliOSSException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Data
@Slf4j
public class AliOSSDownloadManager {
    private final OSS aliOSSClient;

    /**
     * 流式下载（Java SDK V1）
     * 在处理大文件或逐步处理数据时，您可以通过流式下载从OSS逐块读取文件内容，
     * 避免一次性加载整个文件到内存中，从而提高程序的效率和性能。
     * 这种方法适合下载超过内存限制的文件、实时处理数据以减少内存占用，
     * 以及通过网络分步获取数据的场景。
     *
     * @param bucketName 存储空间名
     * @param objectName 文件名
     * @return 字节数组
     */
    public byte[] downStream(String bucketName, String objectName) {


        try (
                OSSObject ossObject = aliOSSClient.getObject(bucketName, objectName);
                InputStream inputStream = ossObject.getObjectContent();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

            // ossObject包含文件所在的存储空间名称、文件名称、文件元数据以及一个输入流。
            // 读取文件内容到字节数组。
            byte[] readBuffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(readBuffer)) != -1) {
                byteArrayOutputStream.write(readBuffer, 0, bytesRead);
            }
            // 获取最终的字节数组。
            return byteArrayOutputStream.toByteArray();
        } catch (OSSException oe) {
            throw new AliOSSException(oe.getErrorCode());
        } catch (ClientException ce) {
            throw new AliOSSException(ce.getErrorCode());
        } catch (IOException e) {
            throw new AliOSSException(e);
        }
    }

    /**
     * 下载单个文件到本地
     * 下载Object到本地文件，并保存到指定的本地路径中。如果指定的本地文件存在会覆盖，不存在则新建。
     * 如果未指定本地路径，则下载后的文件默认保存到示例程序所属项目对应本地路径中。
     *
     * @param bucketName 存储空间名称。
     * @param objectName 文件对象名，不包含Bucket名称在内的Object完整路径，例如testfolder/exampleobject.txt。
     * @param pathName   本地路径，Object下载到本地的完整路径。
     */
    public void downFileToLocal(String bucketName, String objectName, String pathName) {
        try {
            aliOSSClient.getObject(new GetObjectRequest(bucketName, objectName), new File(pathName));
        } catch (OSSException oe) {
            throw new AliOSSException(oe.getErrorCode());
        } catch (ClientException ce) {
            throw new AliOSSException(ce.getErrorCode());
        }
    }

    /**
     * 批量下载文件到本地
     *
     * @param bucketName        Bucket名称
     * @param folderPrefix      要下载的文件夹前缀，例如"images/"，如果要下载整个bucket则填写""
     * @param localDownloadPath 本地下载目录，例如"./batch_downloads/"
     */
    public void batchDownFileToLocal(String bucketName, String folderPrefix, String localDownloadPath) {

        try {
            // 确保本地下载目录存在
            AliOSSDownloadManager.createDirectoryIfNotExists(localDownloadPath);
            // 批量下载文件
            AliOSSDownloadManager.batchDownloadObjects(aliOSSClient, bucketName, folderPrefix, localDownloadPath);
        } catch (OSSException oe) {
            throw new AliOSSException(oe.getErrorCode());
        } catch (ClientException ce) {
            throw new AliOSSException(ce.getErrorCode());
        }
    }

    /**
     * 批量下载OSS中的文件到本地
     *
     * @param ossClient         OSS客户端
     * @param bucketName        存储桶名称
     * @param folderPrefix      文件夹前缀
     * @param localDownloadPath 本地下载路径
     */
    public static void batchDownloadObjects(OSS ossClient, String bucketName, String folderPrefix, String localDownloadPath) {
        String nextMarker = null;
        ObjectListing objectListing;
        int downloadCount = 0;
        long totalSize = 0;
        int failedCount = 0;

        log.info("开始批量下载文件...");
        log.info("源路径: " + bucketName + "/" + folderPrefix);
        log.info("本地路径: " + localDownloadPath);
        log.info("----------------------------------------");

        long startTime = System.currentTimeMillis();

        do {
            // 列举文件
            ListObjectsRequest listObjectsRequest = new ListObjectsRequest(bucketName)
                    .withPrefix(folderPrefix)
                    .withMarker(nextMarker)
                    .withMaxKeys(1000); // 每次最多列举1000个文件

            objectListing = ossClient.listObjects(listObjectsRequest);
            List<OSSObjectSummary> sums = objectListing.getObjectSummaries();

            for (OSSObjectSummary s : sums) {
                // 跳过文件夹（以/结尾的对象）
                if (s.getKey().endsWith("/")) {
                    continue;
                }

                try {
                    // 构造本地文件路径
                    String localFilePath = constructLocalFilePath(localDownloadPath, s.getKey(), folderPrefix);

                    // 创建本地文件的父目录
                    File localFile = new File(localFilePath);
                    createDirectoryIfNotExists(localFile.getParent());

                    // 检查文件是否已存在，避免重复下载
                    if (localFile.exists() && localFile.length() == s.getSize()) {
                        log.info("文件已存在，跳过下载: " + s.getKey());
                        downloadCount++;
                        totalSize += s.getSize();
                        continue;
                    }

                    // 下载文件
                    log.info("正在下载: " + s.getKey() + " -> " + localFilePath);

                    // 使用临时文件避免下载过程中的文件损坏
                    File tempFile = new File(localFilePath + ".tmp");
                    try {
                        ossClient.getObject(new GetObjectRequest(bucketName, s.getKey()), tempFile);

                        // 下载完成后重命名为最终文件
                        if (tempFile.renameTo(localFile)) {
                            downloadCount++;
                            totalSize += s.getSize();
                            log.info("下载完成: " + s.getKey() + " (大小: " + formatFileSize(s.getSize()) + ")");
                        } else {
                            throw new IOException("无法重命名临时文件: " + tempFile.getPath() + " -> " + localFile.getPath());
                        }
                    } finally {
                        // 清理临时文件
                        if (tempFile.exists()) {
                            tempFile.delete();
                        }
                    }

                } catch (Exception e) {
                    failedCount++;
                    log.error("下载文件失败: " + s.getKey() + ", 错误: " + e.getMessage());
                    // 记录详细错误信息用于调试
                    if (e instanceof OSSException) {
                        OSSException oe = (OSSException) e;
                        log.error("OSS错误码: " + oe.getErrorCode() + ", 请求ID: " + oe.getRequestId());
                    }
                }
            }

            nextMarker = objectListing.getNextMarker();
        } while (objectListing.isTruncated());

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        log.info("----------------------------------------");
        log.info("批量下载完成！");
        log.info("总共下载文件数: " + downloadCount);
        log.info("下载失败文件数: " + failedCount);
        log.info("总下载大小: " + formatFileSize(totalSize));
        log.info("总耗时: " + formatDuration(duration));
        log.info("平均下载速度: " + formatSpeed(totalSize, duration));
    }

    /**
     * 构造本地文件路径
     *
     * @param localDownloadPath 本地下载根目录
     * @param objectKey         OSS对象键
     * @param folderPrefix      文件夹前缀
     * @return 本地文件完整路径
     */
    private static String constructLocalFilePath(String localDownloadPath, String objectKey, String folderPrefix) {
        // 移除前缀，保持相对路径结构
        String relativePath = objectKey;
        if (folderPrefix != null && !folderPrefix.isEmpty() && objectKey.startsWith(folderPrefix)) {
            relativePath = objectKey.substring(folderPrefix.length());
        }

        // 确保路径分隔符正确
        String normalizedPath = localDownloadPath.endsWith(File.separator) ?
                localDownloadPath : localDownloadPath + File.separator;

        return normalizedPath + relativePath.replace("/", File.separator);
    }

    /**
     * 创建目录（如果不存在）
     *
     * @param dirPath 目录路径
     */
    private static void createDirectoryIfNotExists(String dirPath) {
        if (dirPath == null || dirPath.isEmpty()) {
            return;
        }

        try {
            File dir = new File(dirPath);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (created) {
                    log.info("创建目录: " + dirPath);
                } else if (!dir.exists()) {
                    throw new IOException("无法创建目录: " + dirPath);
                }
            }
        } catch (Exception e) {
            log.error("创建目录失败: " + dirPath + ", 错误: " + e.getMessage());
            throw new RuntimeException("创建目录失败", e);
        }
    }

    /**
     * 格式化文件大小
     *
     * @param size 文件大小（字节）
     * @return 格式化后的文件大小字符串
     */
    private static String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 格式化时间长度
     *
     * @param duration 时间长度（毫秒）
     * @return 格式化后的时间字符串
     */
    private static String formatDuration(long duration) {
        long seconds = duration / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        if (hours > 0) {
            return String.format("%d小时%d分钟%d秒", hours, minutes % 60, seconds % 60);
        } else if (minutes > 0) {
            return String.format("%d分钟%d秒", minutes, seconds % 60);
        } else {
            return String.format("%d秒", seconds);
        }
    }

    /**
     * 格式化下载速度
     *
     * @param totalBytes 总字节数
     * @param durationMs 持续时间（毫秒）
     * @return 格式化后的速度字符串
     */
    private static String formatSpeed(long totalBytes, long durationMs) {
        if (durationMs <= 0) {
            return "N/A";
        }

        double bytesPerSecond = (double) totalBytes / (durationMs / 1000.0);

        if (bytesPerSecond < 1024) {
            return String.format("%.2f B/s", bytesPerSecond);
        } else if (bytesPerSecond < 1024 * 1024) {
            return String.format("%.2f KB/s", bytesPerSecond / 1024.0);
        } else if (bytesPerSecond < 1024 * 1024 * 1024) {
            return String.format("%.2f MB/s", bytesPerSecond / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB/s", bytesPerSecond / (1024.0 * 1024.0 * 1024.0));
        }
    }
}
