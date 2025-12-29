package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.mysql.SysRole;
import com.yijia.shopping.service.admin.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.List;

@RestController
@RequestMapping("/admin/role")
@RequiredArgsConstructor
@Tag(name = "角色管理")
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @GetMapping("/list")
    @Operation(summary = "角色列表表")
    @SaCheckPermission(value = "system:role:list", type = "admin")
    public Result<Page<SysRole>> list(@RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sysRoleService.page(new Page<>(pageNo, pageSize)));
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有角色")
    @SaCheckPermission(value = "system:role:list", type = "admin")
    public Result<List<SysRole>> listAll() {
        return Result.success(sysRoleService.list());
    }

    @GetMapping("/{id}")
    @Operation(summary = "角色详情")
    @SaCheckPermission(value = "system:role:list", type = "admin")
    public Result<SysRole> getById(@PathVariable Long id) {
        return Result.success(sysRoleService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增角色")
    @SaCheckPermission(value = "system:role:add", type = "admin")
    @Log(title = "新增角色", type = LogType.CREATE)
    public Result<Boolean> add(@RequestBody SysRole role) {
        return Result.success(sysRoleService.save(role));
    }

    @PutMapping
    @Operation(summary = "修改角色")
    @SaCheckPermission(value = "system:role:edit", type = "admin")
    @Log(title = "修改角色", type = LogType.UPDATE)
    public Result<Boolean> update(@RequestBody SysRole role) {
        return Result.success(sysRoleService.updateById(role));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    @SaCheckPermission(value = "system:role:delete", type = "admin")
    @Log(title = "删除角色", type = LogType.DELETE)
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(sysRoleService.removeById(id));
    }

    @PostMapping("/{roleId}/menus")
    @Operation(summary = "分配菜单")
    @SaCheckPermission(value = "system:role:edit", type = "admin")
    @Log(title = "分配菜单", type = LogType.UPDATE)
    public Result<Void> assignMenus(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        sysRoleService.assignMenus(roleId, menuIds);
        return Result.success(null);
    }

    @GetMapping("/{roleId}/menus")
    @Operation(summary = "获取角色菜单")
    @SaCheckPermission(value = "system:role:list", type = "admin")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) {
        return Result.success(sysRoleService.getMenuIds(roleId));
    }
}
