package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.service.h5.mongo.HotSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 热搜控制器
 */
@RestController
@RequestMapping("/h5/hotsearch")
@RequiredArgsConstructor
@Tag(name = "H5-热搜", description = "热搜词和商品统计")
public class HotSearchController {

    private final HotSearchService hotSearchService;

    /**
     * 获取热搜词和商品总数
     */
    @GetMapping("/keywords")
    @Operation(summary = "获取热搜词列表")
    public Result<Map<String, Object>> getHotKeywords(
            @RequestParam(defaultValue = "10") Integer limit) {

        List<String> keywords = hotSearchService.getHotKeywords(limit);
        long productCount = hotSearchService.getProductCount();

        Map<String, Object> result = new HashMap<>();
        result.put("keywords", keywords);
        result.put("productCount", productCount);

        return Result.success(result);
    }

    /**
     * 获取热搜词及搜索次数
     */
    @GetMapping("/keywords/detail")
    @Operation(summary = "获取热搜词及搜索次数")
    public Result<List<Map<String, Object>>> getHotKeywordsDetail(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(hotSearchService.getHotKeywordsWithCount(limit));
    }

    /**
     * 记录搜索（搜索时调用）
     */
    @PostMapping("/record")
    @Operation(summary = "记录搜索行为")
    public Result<Void> recordSearch(
            @RequestBody Map<String, Object> params,
            HttpServletRequest request) {

        String keyword = (String) params.get("keyword");
        Integer resultCount = params.get("resultCount") != null
                ? ((Number) params.get("resultCount")).intValue()
                : 0;
        Long memberId = StpMemberUtil.isLogin() ? StpMemberUtil.getLoginIdAsLong() : null;
        String ipAddress = getClientIp(request);

        hotSearchService.recordSearch(keyword, memberId, ipAddress, resultCount);

        return Result.success(null);
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个IP取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
