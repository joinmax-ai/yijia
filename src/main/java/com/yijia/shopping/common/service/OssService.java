package com.yijia.shopping.common.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.yijia.shopping.common.config.FileProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 阿里云OSS服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssService {

    private final FileProperties fileProperties;

    private OSS ossClient;

    @PostConstruct
    public void init() {
        FileProperties.Oss oss = fileProperties.getOss();
        if (oss.isEnable() && oss.getEndpoint() != null && !oss.getEndpoint().isEmpty()) {
            ossClient = new OSSClientBuilder().build(
                    oss.getEndpoint(),
                    oss.getAccessKeyId(),
                    oss.getAccessKeySecret());
            log.info("阿里云OSS客户端初始化成功");
        } else {
            log.info("阿里云OSS未启用用或配置不完整，跳过初始化");
        }
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
        }
    }

    /**
     * 上传文件
     *
     * @param file   文件
     * @param folder 目录（如 product, order
     * @return 文件URL
     */
    public String upload(MultipartFile file, String folder) throws IOException {
        if (ossClient == null) {
            throw new RuntimeException("OSS客户端未初始化，请检查配置");
        }

        // 生成文件名：folder/yyyy/MM/dd/uuid.ext
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = folder + "/" + datePath + "/" + UUID.randomUUID().toString().replace("-", "") + ext;

        // 上传文件
        try (InputStream inputStream = file.getInputStream()) {
            return uploadFile(fileName, inputStream, file.getSize());
        }
    }

    /**
     * 上传文件（指定文件路径）
     */
    public String uploadFile(String objectKey, InputStream inputStream, long contentLength) {
        if (ossClient == null) {
            throw new RuntimeException("OSS客户端未初始化，请检查配置");
        }

        FileProperties.Oss oss = fileProperties.getOss();

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(contentLength);

        PutObjectRequest putRequest = new PutObjectRequest(oss.getBucketName(), objectKey, inputStream, metadata);
        ossClient.putObject(putRequest);

        String url = oss.getDomain() + "/" + objectKey;
        log.info("文件上传成功: {}", url);
        return url;
    }

    /**
     * 上传文件（指定文件名和contentType
     */
    public String upload(InputStream inputStream, String fileName, String contentType, long contentLength) {
        if (ossClient == null) {
            throw new RuntimeException("OSS客户端未初始化，请检配置");
        }

        FileProperties.Oss oss = fileProperties.getOss();

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(contentType);
        metadata.setContentLength(contentLength);

        PutObjectRequest putRequest = new PutObjectRequest(oss.getBucketName(), fileName, inputStream, metadata);
        ossClient.putObject(putRequest);

        String url = oss.getDomain() + "/" + fileName;
        log.info("文件上传成功: {}", url);
        return url;
    }

    /**
     * 删除文件
     */
    public void deleteFile(String fileUrl) {
        if (ossClient == null) {
            return;
        }

        FileProperties.Oss oss = fileProperties.getOss();

        // 从URL提取文件
        String fileName = fileUrl.replace(oss.getDomain() + "/", "");
        ossClient.deleteObject(oss.getBucketName(), fileName);
        log.info("文件删除成功: {}", fileName);
    }

    /**
     * 检查OSS是否可用
     */
    public boolean isAvailable() {
        return ossClient != null;
    }
}
