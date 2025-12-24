package com.yijia.shopping.common.service;

import com.yijia.shopping.common.config.FileProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 统一文件存储服务
 * 支持本地存储和OSS存储，可根据配置切换
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final FileProperties fileProperties;
    private final OssService ossService;

    /**
     * 上传文件（使用默认存储类型）
     */
    public String upload(MultipartFile file) throws IOException {
        return upload(file, fileProperties.getDefaultType());
    }

    /**
     * 上传文件（指定存储类型）
     * 
     * @param file        文件
     * @param storageType 存储类型: local/oss
     */
    public String upload(MultipartFile file, String storageType) throws IOException {
        if ("oss".equalsIgnoreCase(storageType)) {
            return uploadToOss(file);
        } else {
            return uploadToLocal(file);
        }
    }

    /**
     * 上传文件（指定路径前款
     */
    public String uploadWithPath(MultipartFile file, String pathPrefix) throws IOException {
        return upload(file, fileProperties.getDefaultType(), pathPrefix);
    }

    /**
     * 上传文件（指定存储类型和路径前缀
     */
    public String upload(MultipartFile file, String storageType, String pathPrefix) throws IOException {
        if ("oss".equalsIgnoreCase(storageType)) {
            return uploadToOss(file, pathPrefix);
        } else {
            return uploadToLocal(file, pathPrefix);
        }
    }

    /**
     * 上传到本地存在
     */
    public String uploadToLocal(MultipartFile file) throws IOException {
        return uploadToLocal(file, null);
    }

    /**
     * 上传到本地存储（指定路径前缀
     */
    public String uploadToLocal(MultipartFile file, String pathPrefix) throws IOException {
        if (!fileProperties.getLocal().isEnable()) {
            throw new RuntimeException("本地存储未启用");
        }

        // 生成文件路径
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

        // 完整路径
        String relativePath = datePath + "/" + newFilename;
        if (pathPrefix != null && !pathPrefix.isEmpty()) {
            relativePath = pathPrefix + "/" + relativePath;
        }
        String fullPath = fileProperties.getLocal().getPath() + "/" + relativePath;

        // 创建目录
        Path dirPath;
        if (pathPrefix != null && !pathPrefix.isEmpty()) {
            dirPath = Paths.get(fileProperties.getLocal().getPath(), pathPrefix, datePath);
        } else {
            dirPath = Paths.get(fileProperties.getLocal().getPath(), datePath);
        }
        Files.createDirectories(dirPath);

        // 保存文件
        File dest = new File(fullPath);
        file.transferTo(dest);

        log.info("文件上传到本 {}", fullPath);

        // 返回访问URL
        return fileProperties.getLocal().getDomain() +
                fileProperties.getLocal().getPrefix() + "/" + relativePath;
    }

    /**
     * 上传到OSS
     */
    public String uploadToOss(MultipartFile file) throws IOException {
        return uploadToOss(file, null);
    }

    /**
     * 上传到OSS（指定路径前款
     */
    public String uploadToOss(MultipartFile file, String pathPrefix) throws IOException {
        if (!fileProperties.getOss().isEnable()) {
            throw new RuntimeException("OSS存储未启用");
        }

        // 生成文件路径
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

        String objectKey;
        if (pathPrefix != null && !pathPrefix.isEmpty()) {
            objectKey = fileProperties.getOss().getPrefix() + "/" + pathPrefix + "/" + datePath + "/" + newFilename;
        } else {
            objectKey = fileProperties.getOss().getPrefix() + "/" + datePath + "/" + newFilename;
        }

        // 调用OSS服务上传
        return ossService.uploadFile(objectKey, file.getInputStream(), file.getSize());
    }

    /**
     * 删除文件（使用默认存储类型）
     */
    public boolean delete(String url) {
        return delete(url, fileProperties.getDefaultType());
    }

    /**
     * 删除文件（指定存储类型）
     */
    public boolean delete(String url, String storageType) {
        if ("oss".equalsIgnoreCase(storageType)) {
            return deleteFromOss(url);
        } else {
            return deleteFromLocal(url);
        }
    }

    /**
     * 从本地删
     */
    public boolean deleteFromLocal(String url) {
        try {
            // 从URL提取相对路径
            String prefix = fileProperties.getLocal().getDomain() + fileProperties.getLocal().getPrefix();
            if (url.startsWith(prefix)) {
                String relativePath = url.substring(prefix.length());
                String fullPath = fileProperties.getLocal().getPath() + relativePath;
                File file = new File(fullPath);
                if (file.exists()) {
                    boolean deleted = file.delete();
                    log.info("本地文件删除: {} -> {}", fullPath, deleted);
                    return deleted;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("删除本地文件失败", e);
            return false;
        }
    }

    /**
     * 从OSS删除
     */
    public boolean deleteFromOss(String url) {
        try {
            ossService.deleteFile(url);
            return true;
        } catch (Exception e) {
            log.error("删除OSS文件失败", e);
            return false;
        }
    }

    /**
     * 获取文件扩展
     */
    private String getExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int lastDot = filename.lastIndexOf(".");
        if (lastDot == -1) {
            return "";
        }
        return filename.substring(lastDot);
    }

    /**
     * 获取存储类型
     */
    public String getStorageType(String url) {
        if (url == null) {
            return null;
        }
        if (url.startsWith(fileProperties.getLocal().getDomain())) {
            return "local";
        }
        if (fileProperties.getOss().isEnable() &&
                url.contains(fileProperties.getOss().getDomain())) {
            return "oss";
        }
        return null;
    }
}
