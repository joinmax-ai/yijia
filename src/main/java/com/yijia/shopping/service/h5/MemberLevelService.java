package com.yijia.shopping.service.h5;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.service.mongo.NotificationService;
import com.yijia.shopping.common.service.TwoLevelCacheService;
import com.yijia.shopping.dao.h5.MemberDao;
import com.yijia.shopping.dao.h5.MemberLevelDao;
import com.yijia.shopping.entity.h5.mysql.Member;
import com.yijia.shopping.entity.h5.mysql.MemberLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员等级服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberLevelService {

    private final MemberLevelDao memberLevelDao;
    private final MemberDao memberDao;
    private final TwoLevelCacheService cacheService;
    private final NotificationService notificationService;

    private static final String CACHE_ALL_LEVELS = "member:levels:all";
    private static final long CACHE_TTL = 3600; // 1小时

    /**
     * 获取所有会员等级
     */
    public List<MemberLevel> getAllLevels() {
        String cached = cacheService.getOrLoad(CACHE_ALL_LEVELS, CACHE_TTL, "long", () -> {
            List<MemberLevel> levels = memberLevelDao.selectList(
                    new LambdaQueryWrapper<MemberLevel>()
                            .eq(MemberLevel::getStatus, 1)
                            .orderByAsc(MemberLevel::getSort));
            return JSON.toJSONString(levels);
        });
        return cached != null ? JSON.parseArray(cached, MemberLevel.class) : List.of();
    }

    /**
     * 根据成长值获取对应等级
     */
    public MemberLevel getLevelByGrowthValue(Integer growthValue) {
        return memberLevelDao.findLevelByGrowthValue(growthValue);
    }

    /**
     * 获取会员当前等级
     */
    public MemberLevel getMemberLevel(Long memberId) {
        Member member = memberDao.selectById(memberId);
        if (member == null) {
            return null;
        }
        Integer growthValue = member.getGrowthValue() != null ? member.getGrowthValue() : 0;
        return getLevelByGrowthValue(growthValue);
    }

    /**
     * 增加成长值
     */
    @Transactional
    public void addGrowthValue(Long memberId, int growth, String source) {
        Member member = memberDao.selectById(memberId);
        if (member == null) {
            return;
        }

        // 更新成长
        int oldGrowth = member.getGrowthValue() != null ? member.getGrowthValue() : 0;
        int newGrowth = oldGrowth + growth;
        member.setGrowthValue(newGrowth);
        memberDao.updateById(member);

        // 检查是否升级
        MemberLevel oldLevel = getLevelByGrowthValue(oldGrowth);
        MemberLevel newLevel = getLevelByGrowthValue(newGrowth);

        if (newLevel != null && (oldLevel == null || !oldLevel.getId().equals(newLevel.getId()))) {
            log.info("会员{}升级到{}, growth: {} -> {}", memberId, newLevel.getName(), oldGrowth, newGrowth);
            // 发送升级通知
            String oldLevelName = oldLevel != null ? oldLevel.getName() : "普通会员";
            notificationService.sendLevelUpNotification(memberId, oldLevelName, newLevel.getName());
        }
    }

    /**
     * 订单完成增加成长
     */
    @Transactional
    public void addGrowthFromOrder(Long memberId, BigDecimal orderAmount) {
        // 每消元获成长
        int growth = orderAmount.intValue();
        if (growth > 0) {
            addGrowthValue(memberId, growth, "order");
        }
    }

    /**
     * 计算会员折扣
     */
    public BigDecimal calculateDiscountPrice(Long memberId, BigDecimal originalPrice) {
        MemberLevel level = getMemberLevel(memberId);
        if (level == null || level.getDiscountRate() == null) {
            return originalPrice;
        }
        return originalPrice.multiply(level.getDiscountRate()).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 检查是否免邮
     */
    public boolean checkFreeShipping(Long memberId, BigDecimal orderAmount) {
        MemberLevel level = getMemberLevel(memberId);
        if (level == null) {
            return false;
        }
        // 门槛表示无条件免
        if (level.getFreeShippingThreshold() == null ||
                level.getFreeShippingThreshold().compareTo(BigDecimal.ZERO) == 0) {
            return true;
        }
        return orderAmount.compareTo(level.getFreeShippingThreshold()) >= 0;
    }

    /**
     * 计算积分倍率
     */
    public BigDecimal getPointsMultiplier(Long memberId) {
        MemberLevel level = getMemberLevel(memberId);
        if (level == null || level.getPointsMultiplier() == null) {
            return BigDecimal.ONE;
        }
        return level.getPointsMultiplier();
    }

    /**
     * 清除等级缓存
     */
    public void clearCache() {
        cacheService.delete(CACHE_ALL_LEVELS, "long");
    }
}
