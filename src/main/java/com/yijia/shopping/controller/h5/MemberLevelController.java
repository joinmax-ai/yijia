package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mysql.MemberLevel;
import com.yijia.shopping.service.h5.MemberLevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * H5会员等级控制器
 */
@RestController
@RequestMapping("/h5/level")
@RequiredArgsConstructor
@Tag(name = "H5-会员等级", description = "会员等级相关接口")
public class MemberLevelController {

    private final MemberLevelService memberLevelService;

    @GetMapping("/list")
    @Operation(summary = "款有等级列")
    public Result<List<MemberLevel>> list() {
        return Result.success(memberLevelService.getAllLevels());
    }

    @GetMapping("/current")
    @Operation(summary = "当前等级")
    public Result<Map<String, Object>> current(@RequestAttribute Long memberId) {
        MemberLevel level = memberLevelService.getMemberLevel(memberId);

        Map<String, Object> result = new HashMap<>();
        result.put("level", level);

        // 计算下一等级和所款成长
        List<MemberLevel> allLevels = memberLevelService.getAllLevels();
        MemberLevel nextLevel = null;
        for (MemberLevel l : allLevels) {
            if (level == null || l.getGrowthValue() > level.getGrowthValue()) {
                nextLevel = l;
                break;
            }
        }
        result.put("nextLevel", nextLevel);

        return Result.success(result);
    }

    @GetMapping("/privileges")
    @Operation(summary = "当前等级权益")
    public Result<Map<String, Object>> privileges(@RequestAttribute Long memberId) {
        MemberLevel level = memberLevelService.getMemberLevel(memberId);

        Map<String, Object> privileges = new HashMap<>();
        if (level != null) {
            privileges.put("levelName", level.getName());
            privileges.put("discountRate", level.getDiscountRate());
            privileges.put("freeShippingThreshold", level.getFreeShippingThreshold());
            privileges.put("pointsMultiplier", level.getPointsMultiplier());
            privileges.put("exclusiveService", level.getExclusiveService() == 1);
            privileges.put("priorityShipping", level.getPriorityShipping() == 1);
            privileges.put("birthdayGift", level.getBirthdayGift() == 1);
        } else {
            privileges.put("levelName", "普会");
            privileges.put("discountRate", 1.0);
            privileges.put("freeShippingThreshold", null);
            privileges.put("pointsMultiplier", 1.0);
            privileges.put("exclusiveService", false);
            privileges.put("priorityShipping", false);
            privileges.put("birthdayGift", false);
        }

        return Result.success(privileges);
    }
}
