package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.stp.StpUtil;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.annotation.NoRepeatSubmit;
import com.yijia.shopping.common.client.ApiClient;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.enums.LogType;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.UserCacheService;
import com.yijia.shopping.common.util.PasswordUtils;
import com.yijia.shopping.common.util.SignUtils;
import com.yijia.shopping.entity.admin.SysUser;
import com.yijia.shopping.entity.common.dto.LoginRequest;
import com.yijia.shopping.entity.h5.dto.RegisterRequest;
import com.yijia.shopping.service.admin.SysUserService;
import com.yijia.shopping.service.h5.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 后台管理认证控制器
 */
@RestController
@RequestMapping("/api/auth/admin")
@RequiredArgsConstructor
@Tag(name = "后台认证", description = "Admin后台登录/注册/登出")
public class AdminAuthController {

    private final SysUserService sysUserService;
    private final UserCacheService userCacheService;
    private final TokenService tokenService;
    private final ApiClient apiClient;

    @PostMapping("/login")
    @Operation(summary = "后台登录")
    @Log(title = "后台登录", type = LogType.LOGIN)
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        SysUser user = sysUserService.getByUsername(request.getUsername());
        if (user == null) {
            return Result.fail("用户名或密码错误");
        }

        // 使用BCrypt验证密码
        if (!PasswordUtils.matches(request.getPassword(), user.getPassword())) {
            return Result.fail("用户名或密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.fail("账号已禁用");
        }

        // Sa-Token login
        StpUtil.login(user.getId());

        // Update login info
        user.setLoginTime(LocalDateTime.now());
        sysUserService.updateById(user);

        // 缓存用户信息
        userCacheService.cacheAdminUser(user);
        // 添加到在线用户列表
        userCacheService.addOnlineAdminUser(user.getId());

        Map<String, Object> tokenInfo = new HashMap<>();
        tokenInfo.put("tokenName", StpUtil.getTokenName());
        tokenInfo.put("tokenValue", StpUtil.getTokenValue());

        return Result.success(tokenInfo);
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前登录用户信息")
    public Result<Map<String, Object>> getInfo() {
        if (!StpUtil.isLogin()) {
            return Result.fail("未登录");
        }

        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserService.getById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }

        // 获取用户菜单（带缓存）
        var menus = userCacheService.getAdminUserMenus(userId);

        // 用户基本信息
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());

        Map<String, Object> result = new HashMap<>();
        result.put("userInfo", userInfo);
        result.put("menus", menus);

        return Result.success(result);
    }

    @PostMapping("/register")
    @Operation(summary = "后台用户注册")
    @Log(title = "后台用户注册", type = LogType.CREATE)
    @NoRepeatSubmit(lockTime = 5)
    public Result<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        // 检查用户名是否已存在
        SysUser existing = sysUserService.getByUsername(request.getUsername());
        if (existing != null) {
            return Result.fail("用户名已存在");
        }

        // 创建新用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtils.encode(request.getPassword())); // BCrypt加密
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        sysUserService.save(user);

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        return Result.success(result);
    }

    @PostMapping("/logout")
    @Operation(summary = "后台登出")
    public Result<Void> logout() {
        if (StpUtil.isLogin()) {
            long userId = StpUtil.getLoginIdAsLong();
            userCacheService.removeOnlineAdminUser(userId);
            userCacheService.clearAdminUserCache(userId);
        }
        StpUtil.logout();
        return Result.success(null);
    }

    /**
     * 获取访问令牌 (第三方对接用)
     */
    @PostMapping("/token")
    @Operation(summary = "获取访问令牌")
    public Result<Map<String, Object>> getToken(
            @RequestParam String appKey,
            @RequestParam String appSecret,
            @RequestParam String timestamp,
            @RequestParam String sign) {
        if (!SignUtils.isTimestampValid(timestamp)) {
            return Result.fail(ErrorCode.PARAM_ERROR, "时间戳已过期");
        }
        if (!appKey.equals(apiClient.getAppKey()) || !appSecret.equals(apiClient.getAppSecret())) {
            return Result.fail(ErrorCode.AUTH_FAILED);
        }
        Map<String, String> params = new HashMap<>();
        params.put("appKey", appKey);
        params.put("appSecret", appSecret);
        if (!SignUtils.verifySign(params, sign, timestamp, apiClient.getSecret())) {
            return Result.fail(ErrorCode.SIGN_ERROR);
        }
        String token = tokenService.generateToken();
        Map<String, Object> result = new HashMap<>();
        result.put("access_token", token);
        result.put("expires_in", tokenService.getExpiresIn());
        return Result.success(result);
    }
}
