package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.mysql.SysUser;
import com.yijia.shopping.service.admin.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.List;

@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
@Tag(name = "后台用户管理")
public class SysUserController {

    private final SysUserService sysUserService;

    @GetMapping("/list")
    @Operation(summary = "用户列表")
    @SaCheckPermission(value = "system:user:list", type = "admin")
    public Result<Page<SysUser>> list(@RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sysUserService.page(new Page<>(pageNo, pageSize)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "用户详情")
    @SaCheckPermission(value = "system:user:list", type = "admin")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(sysUserService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增用户")
    @SaCheckPermission(value = "system:user:add", type = "admin")
    @Log(title = "新增用户", type = LogType.CREATE)
    public Result<Boolean> add(@RequestBody SysUser user) {
        return Result.success(sysUserService.save(user));
    }

    @PutMapping
    @Operation(summary = "修改用户")
    @SaCheckPermission(value = "system:user:edit", type = "admin")
    @Log(title = "修改用户", type = LogType.UPDATE)
    public Result<Boolean> update(@RequestBody SysUser user) {
        return Result.success(sysUserService.updateById(user));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    @SaCheckPermission(value = "system:user:delete", type = "admin")
    @Log(title = "删除用户", type = LogType.DELETE)
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(sysUserService.removeById(id));
    }

    @PostMapping("/{userId}/roles")
    @Operation(summary = "分配角色")
    @SaCheckPermission(value = "system:user:edit", type = "admin")
    @Log(title = "分配角色", type = LogType.UPDATE)
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(userId, roleIds);
        return Result.success(null);
    }

    @GetMapping("/{userId}/roles")
    @Operation(summary = "获取用户角色")
    @SaCheckPermission(value = "system:user:list", type = "admin")
    public Result<List<Long>> getRoleIds(@PathVariable Long userId) {
        return Result.success(sysUserService.getRoleIds(userId));
    }

    @PutMapping("/{userId}/password")
    @Operation(summary = "重置密码")
    @SaCheckPermission(value = "system:user:resetPwd", type = "admin")
    @Log(title = "重置密码", type = LogType.UPDATE)
    public Result<Void> resetPassword(@PathVariable Long userId, @RequestBody String password) {
        sysUserService.resetPassword(userId, password);
        return Result.success(null);
    }
}
