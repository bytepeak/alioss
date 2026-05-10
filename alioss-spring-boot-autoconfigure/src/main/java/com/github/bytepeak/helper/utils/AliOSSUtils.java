package com.github.bytepeak.helper.utils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Random;
import java.util.regex.Pattern;

public class AliOSSUtils {

    // OSS bucket 名称校验正则
    private static final Pattern BUCKET_PATTERN =
            Pattern.compile("^[a-z0-9][a-z0-9-]{1,61}[a-z0-9]$");


    public static void validateBucketName(String bucketName) {
        if (!BUCKET_PATTERN.matcher(bucketName).matches()) {
            throw new IllegalArgumentException("非法的 bucket 名称：" + bucketName);
        }
    }


    public static String generateObjectName(String originalObjectName) {
        Path p = Paths.get(originalObjectName);
        String directory = (p.getParent() != null) ? p.getParent().toString() : "";
        String fileName = p.getFileName().toString();

        int lastDot = fileName.lastIndexOf('.');
        String name = (lastDot > 0) ? fileName.substring(0, lastDot) : fileName;
        String ext = (lastDot > 0 && lastDot < fileName.length() - 1) ? fileName.substring(lastDot + 1) : "";
        String timeStr = Long.toString(Instant.now().toEpochMilli());

        // 拼接新的文件名,格式 directory/name-timeStr.ext
        return directory + (directory.isEmpty() ? "" : "/") + name + "-" + timeStr + "." + ext;
    }


    public static String generateBucketName(String prefix) {
        if (prefix == null) prefix = "tmp";
        // 只保留小写字母、数字和-
        String clean = prefix.toLowerCase().replaceAll("[^a-z0-9-]", "-");
        // 合并连续的 -
        clean = clean.replaceAll("-{2,}", "-");
        // 去掉首尾 -
        clean = clean.replaceAll("^-|-$", "");

        // 长度不足 3 ， 则补齐
        if (clean.length() < 3) clean = "tmp-" + clean;

        String candidate = String.format("%s-%d-%03d",
                clean, Instant.now().toEpochMilli(),
                new Random().nextInt(1000)
        );

        if (!BUCKET_PATTERN.matcher(candidate).matches()) {
            throw new IllegalArgumentException("生成的 bucketName 不合法：" + candidate);
        }

        return candidate;
    }
}
