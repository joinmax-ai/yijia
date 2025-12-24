package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.SysDictType;
import com.yijia.shopping.entity.admin.SysDictData;
import com.yijia.shopping.service.admin.SysDictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dict")
@RequiredArgsConstructor
@Tag(name = "字典管理")
public class SysDictController {

    private final SysDictService sysDictService;

    @GetMapping("/type/list")
    @Operation(summary = "字典类型列表")
    @SaCheckPermission("system:dict:list")
    @Log(title = "字典类型列表", type = LogType.QUERY)
    public Result<Page<SysDictType>> listType(@RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sysDictService.page(new Page<>(pageNo, pageSize)));
    }

    @PostMapping("/type")
    @Operation(summary = "新增字典类型")
    @Log(title = "新增字典类型", type = LogType.CREATE)
    public Result<Boolean> addType(@RequestBody SysDictType dictType) {
        return Result.success(sysDictService.save(dictType));
    }

    @PutMapping("/type")
    @Operation(summary = "修改字典类型")
    @Log(title = "修改字典类型", type = LogType.UPDATE)
    public Result<Boolean> updateType(@RequestBody SysDictType dictType) {
        return Result.success(sysDictService.updateById(dictType));
    }

    @DeleteMapping("/type/{id}")
    @Operation(summary = "删除字典类型")
    @Log(title = "删除字典类型", type = LogType.DELETE)
    public Result<Boolean> deleteType(@PathVariable Long id) {
        return Result.success(sysDictService.removeById(id));
    }

    @GetMapping("/data/{dictType}")
    @Operation(summary = "获取字典数据")
    @Log(title = "获取字典数据", type = LogType.QUERY)
    public Result<List<SysDictData>> getDataByType(@PathVariable String dictType) {
        return Result.success(sysDictService.getDictDataByType(dictType));
    }
}
