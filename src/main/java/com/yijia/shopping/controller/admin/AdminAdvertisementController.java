package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.AdvertisementDao;
import com.yijia.shopping.entity.admin.Advertisement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台广告管理控制器
 */
@RestController
@RequestMapping("/admin/advertisement")
@RequiredArgsConstructor
@Tag(name = "后台-广告管理", description = "广告/轮播图管")
@SaCheckPermission("marketing:ad:list")
public class AdminAdvertisementController {

    private final AdvertisementDao advertisementDao;

    @GetMapping("/list")
    @Operation(summary = "广告列表")
    @Log(title = "广告列表", type = LogType.QUERY)
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String position,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<Advertisement> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Advertisement> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(position)) {
            wrapper.eq(Advertisement::getPosition, position);
        }
        if (status != null) {
            wrapper.eq(Advertisement::getStatus, status);
        }

        wrapper.orderByAsc(Advertisement::getSort).orderByDesc(Advertisement::getCreateTime);
        advertisementDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "广告详情")
    @Log(title = "广告详情", type = LogType.QUERY)
    public Result<Advertisement> detail(@PathVariable Long id) {
        Advertisement ad = advertisementDao.selectById(id);
        if (ad == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "广告不存在");
        }
        return Result.success(ad);
    }

    @PostMapping
    @Operation(summary = "新增广告")
    @Log(title = "新增广告", type = LogType.CREATE)
    public Result<Advertisement> create(@RequestBody AdvertisementRequest request) {
        Advertisement ad = new Advertisement();
        ad.setName(request.getName());
        ad.setPosition(request.getPosition());
        ad.setImage(request.getImage());
        ad.setLink(request.getLink());
        ad.setLinkType(request.getLinkType());
        ad.setLinkValue(request.getLinkValue());
        ad.setSort(request.getSort() != null ? request.getSort() : 0);
        ad.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        ad.setStartTime(request.getStartTime());
        ad.setEndTime(request.getEndTime());
        ad.setCreateTime(LocalDateTime.now());
        ad.setUpdateTime(LocalDateTime.now());
        advertisementDao.insert(ad);

        return Result.success(ad);
    }

    @PutMapping
    @Operation(summary = "修改广告")
    @Log(title = "修改广告", type = LogType.UPDATE)
    public Result<Advertisement> update(@RequestBody AdvertisementRequest request) {
        Advertisement ad = advertisementDao.selectById(request.getId());
        if (ad == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "广告不存在");
        }

        ad.setName(request.getName());
        ad.setPosition(request.getPosition());
        ad.setImage(request.getImage());
        ad.setLink(request.getLink());
        ad.setLinkType(request.getLinkType());
        ad.setLinkValue(request.getLinkValue());
        ad.setSort(request.getSort());
        ad.setStatus(request.getStatus());
        ad.setStartTime(request.getStartTime());
        ad.setEndTime(request.getEndTime());
        ad.setUpdateTime(LocalDateTime.now());
        advertisementDao.updateById(ad);

        return Result.success(ad);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除广告")
    @Log(title = "删除广告", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        advertisementDao.deleteById(id);
        return Result.success(null);
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除广告")
    @Log(title = "批量删除广告", type = LogType.DELETE)
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        advertisementDao.deleteBatchIds(ids);
        return Result.success(null);
    }

    @Data
    public static class AdvertisementRequest {
        private Long id;
        private String name;
        private String position;
        private String image;
        private String link;
        private Integer linkType;
        private String linkValue;
        private Integer sort;
        private Integer status;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
    }
}
