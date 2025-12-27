package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import cn.dev33.satoken.stp.StpUtil;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 通用文件上传接口
 */
@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
@Tag(name = "通用-文件上传", description = "通用文件上传接口")
public class H5CommonController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    @Operation(summary = "文件上传")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        // Require login for H5 upload
        StpUtil.checkLogin();

        try {
            String url = fileStorageService.uploadWithPath(file, "member");
            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("name", file.getOriginalFilename());
            return Result.success(result);
        } catch (IOException e) {
            return Result.fail("文件上传失败: " + e.getMessage());
        }
    }
}
