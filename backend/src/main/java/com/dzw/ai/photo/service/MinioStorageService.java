package com.dzw.ai.photo.service;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;

@Service
public class MinioStorageService {
    private final MinioClient minioClient;

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.public-endpoint}")
    private String publicEndpoint;

    @Value("${minio.bucket-name}")
    private String bucketName;

    public MinioStorageService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    private void ensureBucket() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build());

            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .build());
            }

            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(bucketName)
                    .config(publicReadPolicy())
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("MinIO bucket 初始化失败：" + e.getMessage(), e);
        }
    }

    public String upload(MultipartFile file, String objectName) {
        try (InputStream inputStream = file.getInputStream()) {
            ensureBucket();

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            return buildFileUrl(objectName);
        } catch (Exception e) {
            throw new RuntimeException("MinIO 上传失败：" + e.getMessage(), e);
        }
    }

    public void deleteByUrl(String fileUrl) {
        String objectName = parseObjectName(fileUrl);
        if (objectName == null || objectName.isBlank()) {
            return;
        }

        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("MinIO 删除失败：" + e.getMessage(), e);
        }
    }

    private String buildFileUrl(String objectName) {
        String baseUrl = isBlank(publicEndpoint) ? endpoint : publicEndpoint;
        return trimEndSlash(baseUrl) + "/" + bucketName + "/" + objectName;
    }

    private String parseObjectName(String fileUrl) {
        if (isBlank(fileUrl)) {
            return null;
        }

        try {
            URI uri = URI.create(fileUrl);
            String path = uri.getPath();
            String bucketPath = "/" + bucketName + "/";
            if (path != null && path.startsWith(bucketPath)) {
                return path.substring(bucketPath.length());
            }
        } catch (IllegalArgumentException e) {
            String bucketPath = "/" + bucketName + "/";
            int index = fileUrl.indexOf(bucketPath);
            if (index >= 0) {
                return fileUrl.substring(index + bucketPath.length());
            }
        }

        return null;
    }

    private String trimEndSlash(String value) {
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String publicReadPolicy() {
        return """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": {
                        "AWS": [
                          "*"
                        ]
                      },
                      "Action": [
                        "s3:GetObject"
                      ],
                      "Resource": [
                        "arn:aws:s3:::%s/*"
                      ]
                    }
                  ]
                }
                """.formatted(bucketName);
    }
}
