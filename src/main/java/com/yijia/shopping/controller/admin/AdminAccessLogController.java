package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.util.MongoUtils;
import com.yijia.shopping.entity.mongo.SysAccessLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台访问日志管理控制器
 */
@RestController
@RequestMapping("/admin/log")
@RequiredArgsConstructor
@Tag(name = "后台-访问日志", description = "系统访问日志管理")
@SaCheckPermission("monitor:log:list")
public class AdminAccessLogController {

    private final MongoUtils mongoUtils;

    @GetMapping("/list")
    @Operation(summary = "日志列表")
    @Log(title = "日志列表", type = LogType.QUERY)
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String requestIp,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Query query = new Query();

        // 标题模糊查询
        if (StringUtils.hasText(title)) {
            query.addCriteria(Criteria.where("title").regex(title, "i"));
        }

        // 日志类型
        if (StringUtils.hasText(logType)) {
            query.addCriteria(Criteria.where("logType").is(logType));
        }

        // 用户
        if (StringUtils.hasText(username)) {
            query.addCriteria(Criteria.where("username").regex(username, "i"));
        }

        // 请求IP
        if (StringUtils.hasText(requestIp)) {
            query.addCriteria(Criteria.where("requestIp").regex(requestIp, "i"));
        }

        // 状态,
        if (status != null) {
            query.addCriteria(Criteria.where("status").is(status));
        }

        // 时间范围
        if (StringUtils.hasText(startDate) && StringUtils.hasText(endDate)) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            LocalDateTime end = LocalDate.parse(endDate).atTime(LocalTime.MAX);
            query.addCriteria(Criteria.where("operateTime").gte(start).lte(end));
        } else if (StringUtils.hasText(startDate)) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            query.addCriteria(Criteria.where("operateTime").gte(start));
        } else if (StringUtils.hasText(endDate)) {
            LocalDateTime end = LocalDate.parse(endDate).atTime(LocalTime.MAX);
            query.addCriteria(Criteria.where("operateTime").lte(end));
        }

        // 统计总数
        long total = mongoUtils.count(query, SysAccessLog.class);

        // 分页查询，按操作时间倒序
        Sort sort = Sort.by(Sort.Direction.DESC, "operateTime");
        List<SysAccessLog> records = mongoUtils.findPage(query, SysAccessLog.class, pageNo, pageSize, sort);

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("current", pageNo);
        result.put("size", pageSize);

        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "日志详情")
    @Log(title = "日志详情", type = LogType.QUERY)
    public Result<SysAccessLog> detail(@PathVariable String id) {
        SysAccessLog log = mongoUtils.findById(id, SysAccessLog.class);
        return Result.success(log);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除日志")
    @Log(title = "删除日志", type = LogType.DELETE)
    @SaCheckPermission("monitor:log:delete")
    public Result<Void> delete(@PathVariable String id) {
        mongoUtils.removeById(id, SysAccessLog.class);
        return Result.success(null);
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除日志")
    @Log(title = "批量删除日志", type = LogType.DELETE)
    @SaCheckPermission("monitor:log:delete")
    public Result<Void> batchDelete(@RequestBody List<String> ids) {
        mongoUtils.removeByIds(ids, SysAccessLog.class);
        return Result.success(null);
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空日志")
    @Log(title = "清空日志", type = LogType.DELETE)
    @SaCheckPermission("monitor:log:clear")
    public Result<Void> clear() {
        Query query = new Query();
        mongoUtils.remove(query, SysAccessLog.class);
        return Result.success(null);
    }

    @GetMapping("/stats")
    @Operation(summary = "日志统计")
    @Log(title = "日志统计", type = LogType.QUERY)
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();

        // 总数
        Query totalQuery = new Query();
        stats.put("total", mongoUtils.count(totalQuery, SysAccessLog.class));

        // 成功
        Query successQuery = new Query(Criteria.where("status").is(1));
        stats.put("success", mongoUtils.count(successQuery, SysAccessLog.class));

        // 失败
        Query failQuery = new Query(Criteria.where("status").is(0));
        stats.put("fail", mongoUtils.count(failQuery, SysAccessLog.class));

        // 今日数量
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Query todayQuery = new Query(Criteria.where("operateTime").gte(todayStart));
        stats.put("today", mongoUtils.count(todayQuery, SysAccessLog.class));

        return Result.success(stats);
    }
}
