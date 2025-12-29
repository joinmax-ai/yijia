package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.h5.MemberPointsDao;
import com.yijia.shopping.entity.h5.mysql.MemberPoints;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员积分服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointsService {

    private final MemberPointsDao memberPointsDao;

    // 积分规则配置
    private static final int POINTS_PER_YUAN = 1; // 每元获得积分
    private static final int SIGN_POINTS = 10; // 签到积分

    /**
     * 获取会员积分余额
     */
    public Integer getBalance(Long memberId) {
        Integer balance = memberPointsDao.getMemberCurrentBalance(memberId);
        return balance != null ? balance : 0;
    }

    /**
     * 查询积分记录
     */
    public Page<MemberPoints> getPointsHistory(Long memberId, Integer type, Integer pageNo, Integer pageSize) {
        Page<MemberPoints> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<MemberPoints> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberPoints::getMemberId, memberId);
        if (type != null) {
            wrapper.eq(MemberPoints::getType, type);
        }
        wrapper.orderByDesc(MemberPoints::getCreateTime);
        return memberPointsDao.selectPage(page, wrapper);
    }

    /**
     * 订单获取积分
     */
    @Transactional
    public MemberPoints earnFromOrder(Long memberId, String orderId, BigDecimal orderAmount) {
        int earnedPoints = orderAmount.intValue() * POINTS_PER_YUAN;
        if (earnedPoints <= 0) {
            return null;
        }

        Integer currentBalance = getBalance(memberId);
        int newBalance = currentBalance + earnedPoints;

        MemberPoints record = new MemberPoints();
        record.setMemberId(memberId);
        record.setType(1); // 获取
        record.setPoints(earnedPoints);
        record.setBalance(newBalance);
        record.setSource("order");
        record.setOrderId(orderId);
        record.setRemark("订单完成获得积分");
        record.setCreateTime(LocalDateTime.now());

        memberPointsDao.insert(record);
        log.info("会员{}订单获得积分: {} -> 余额{}", memberId, earnedPoints, newBalance);
        return record;
    }

    /**
     * 签到获取积分
     */
    @Transactional
    public MemberPoints earnFromSign(Long memberId) {
        // 检查今天是否已签到
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        Long count = memberPointsDao.selectCount(
                new LambdaQueryWrapper<MemberPoints>()
                        .eq(MemberPoints::getMemberId, memberId)
                        .eq(MemberPoints::getSource, "sign")
                        .ge(MemberPoints::getCreateTime, todayStart));
        if (count > 0) {
            return null; // 已签到
        }

        Integer currentBalance = getBalance(memberId);
        int newBalance = currentBalance + SIGN_POINTS;

        MemberPoints record = new MemberPoints();
        record.setMemberId(memberId);
        record.setType(1);
        record.setPoints(SIGN_POINTS);
        record.setBalance(newBalance);
        record.setSource("sign");
        record.setRemark("每日签到");
        record.setCreateTime(LocalDateTime.now());

        memberPointsDao.insert(record);
        log.info("会员{}签到获得积分: {} -> 余额{}", memberId, SIGN_POINTS, newBalance);
        return record;
    }

    /**
     * 消费积分
     */
    @Transactional
    public boolean consumePoints(Long memberId, int points, String orderId, String remark) {
        Integer currentBalance = getBalance(memberId);
        if (currentBalance < points) {
            return false; // 积分不足
        }

        int newBalance = currentBalance - points;

        MemberPoints record = new MemberPoints();
        record.setMemberId(memberId);
        record.setType(2); // 消费
        record.setPoints(points);
        record.setBalance(newBalance);
        record.setSource("order");
        record.setOrderId(orderId);
        record.setRemark(remark != null ? remark : "积分抵扣");
        record.setCreateTime(LocalDateTime.now());

        memberPointsDao.insert(record);
        log.info("会员{}消费积分: {} -> 余额{}", memberId, points, newBalance);
        return true;
    }

    /**
     * 退还积分（订单取消/退款时）
     */
    @Transactional
    public MemberPoints refundPoints(Long memberId, String orderId) {
        // 查找该订单消费的积分
        MemberPoints consumeRecord = memberPointsDao.selectOne(
                new LambdaQueryWrapper<MemberPoints>()
                        .eq(MemberPoints::getMemberId, memberId)
                        .eq(MemberPoints::getOrderId, orderId)
                        .eq(MemberPoints::getType, 2) // 消费记录
                        .last("LIMIT 1"));

        if (consumeRecord == null) {
            return null;
        }

        Integer currentBalance = getBalance(memberId);
        int newBalance = currentBalance + consumeRecord.getPoints();

        MemberPoints record = new MemberPoints();
        record.setMemberId(memberId);
        record.setType(1); // 获取（退还）
        record.setPoints(consumeRecord.getPoints());
        record.setBalance(newBalance);
        record.setSource("refund");
        record.setOrderId(orderId);
        record.setRemark("订单退款退还积分");
        record.setCreateTime(LocalDateTime.now());

        memberPointsDao.insert(record);
        log.info("会员{}退还积分: {} -> 余额{}", memberId, consumeRecord.getPoints(), newBalance);
        return record;
    }
}
