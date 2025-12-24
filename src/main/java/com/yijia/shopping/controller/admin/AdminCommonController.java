package com.yijia.shopping.controller.admin;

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
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 后台通用接口控制器
 */
@RestController
@RequestMapping("/admin/common")
@RequiredArgsConstructor
@Tag(name = "后台-通用接口", description = "通用文件上传等接口")
public class AdminCommonController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    @Operation(summary = "文件上传")
    @Log(title = "文件上传", type = LogType.CREATE)
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
            @RequestParam(value = "path", required = false) String path) {
        try {
            String url;
            if (path != null && !path.isEmpty()) {
                url = fileStorageService.uploadWithPath(file, path);
            } else {
                url = fileStorageService.upload(file);
            }
            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("name", file.getOriginalFilename());
            return Result.success(result);
        } catch (IOException e) {
            return Result.fail("文件上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/delete")
    @Operation(summary = "删除文件")
    @Log(title = "删除文件", type = LogType.DELETE)
    public Result<Void> delete(@RequestParam("url") String url) {
        try {
            fileStorageService.delete(url);
            return Result.success(null);
        } catch (Exception e) {
            return Result.fail("文件删除失败: " + e.getMessage());
        }
    }
}
