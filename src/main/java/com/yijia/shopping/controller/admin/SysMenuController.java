package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.mysql.SysMenu;
import com.yijia.shopping.service.admin.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.List;

@RestController
@RequestMapping("/admin/menu")
@RequiredArgsConstructor
@Tag(name = "菜单管理")
public class SysMenuController {

    private final SysMenuService sysMenuService;

    @GetMapping("/tree")
    @Operation(summary = "菜单树形结构")
    @SaCheckPermission(value = "system:menu:list", type = "admin")
    public Result<List<SysMenu>> getTree() {
        return Result.success(sysMenuService.getMenuTree());
    }

    @GetMapping("/list")
    @Operation(summary = "菜单列表")
    @SaCheckPermission(value = "system:menu:list", type = "admin")
    public Result<List<SysMenu>> list() {
        return Result.success(sysMenuService.listAllMenus());
    }

    @GetMapping("/{id}")
    @Operation(summary = "菜单详情")
    @SaCheckPermission(value = "system:menu:list", type = "admin")
    public Result<SysMenu> getById(@PathVariable Long id) {
        return Result.success(sysMenuService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增菜单")
    @SaCheckPermission(value = "system:menu:add", type = "admin")
    @Log(title = "新增菜单", type = LogType.CREATE)
    public Result<Boolean> add(@RequestBody SysMenu menu) {
        return Result.success(sysMenuService.save(menu));
    }

    @PutMapping
    @Operation(summary = "修改菜单")
    @SaCheckPermission(value = "system:menu:edit", type = "admin")
    @Log(title = "修改菜单", type = LogType.UPDATE)
    public Result<Boolean> update(@RequestBody SysMenu menu) {
        return Result.success(sysMenuService.updateById(menu));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜单")
    @SaCheckPermission(value = "system:menu:delete", type = "admin")
    @Log(title = "删除菜单", type = LogType.DELETE)
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(sysMenuService.removeById(id));
    }
}
