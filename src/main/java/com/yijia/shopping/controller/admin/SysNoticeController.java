package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.SysNotice;
import com.yijia.shopping.service.admin.SysNoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

@RestController
@RequestMapping("/api/admin/notice")
@RequiredArgsConstructor
@Tag(name = "通知公告")
public class SysNoticeController {

    private final SysNoticeService sysNoticeService;

    @GetMapping("/list")
    @Operation(summary = "公告列表")
    @SaCheckPermission("system:notice:list")
    @Log(title = "公告列表", type = LogType.QUERY)
    public Result<Page<SysNotice>> list(@RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer noticeType) {
        return Result.success(sysNoticeService.listNotices(pageNo, pageSize, noticeType));
    }

    @GetMapping("/{id}")
    @Operation(summary = "公告详情")
    @Log(title = "公告详情", type = LogType.QUERY)
    public Result<SysNotice> getById(@PathVariable Long id) {
        return Result.success(sysNoticeService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增公告")
    @Log(title = "新增公告", type = LogType.CREATE)
    public Result<Boolean> add(@RequestBody SysNotice notice) {
        return Result.success(sysNoticeService.save(notice));
    }

    @PutMapping
    @Operation(summary = "修改公告")
    @Log(title = "修改公告", type = LogType.UPDATE)
    public Result<Boolean> update(@RequestBody SysNotice notice) {
        return Result.success(sysNoticeService.updateById(notice));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除公告")
    @Log(title = "删除公告", type = LogType.DELETE)
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(sysNoticeService.removeById(id));
    }
}
