package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.dao.h5.ReturnApplyDao;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.h5.mysql.ReturnApply;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 退款货服务
 * 
 * 退款申请状态: 0-待审核 1-审核通过 2-已完成 3-已拒绝
 * 订单状态: 6-退款中 7-已退款
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReturnService {

    private final ReturnApplyDao returnApplyDao;
    private final OrderDao orderDao;

    /**
     * 申请退款
     * 
     * @return [错误信息, 退货申请对象]
     */
    @Transactional
    public Object[] applyReturn(Long memberId, ReturnApply apply) {
        // 检查是否已存在退款货申请
        ReturnApply existing = returnApplyDao.selectOne(
                new LambdaQueryWrapper<ReturnApply>()
                        .eq(ReturnApply::getMemberId, memberId)
                        .eq(ReturnApply::getOrderId, apply.getOrderId())
                        .eq(ReturnApply::getOrderItemId, apply.getOrderItemId())
                        .in(ReturnApply::getStatus, 0, 1) // 待审核或审核通过
        );
        if (existing != null) {
            return new Object[] { "退款货申请已存在", null };
        }

        apply.setMemberId(memberId);
        apply.setStatus(0); // 待审核
        apply.setCreateTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());
        returnApplyDao.insert(apply);

        // 更新订单状态为"退款中"
        Order order = orderDao.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderId, apply.getOrderId()));
        if (order != null) {
            order.setStatus(6); // 退款中
            order.setUpdateTime(LocalDateTime.now());
            orderDao.updateById(order);
            log.info("订单 {} 状态更新为退款中(6)", apply.getOrderId());
        }

        return new Object[] { null, apply };
    }

    /**
     * 获取款货列表
     */
    public Page<ReturnApply> getReturnList(Long memberId, Integer status, Integer pageNo, Integer pageSize) {
        Page<ReturnApply> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<ReturnApply> wrapper = new LambdaQueryWrapper<ReturnApply>()
                .eq(ReturnApply::getMemberId, memberId)
                .orderByDesc(ReturnApply::getCreateTime);

        if (status != null) {
            wrapper.eq(ReturnApply::getStatus, status);
        }

        return returnApplyDao.selectPage(page, wrapper);
    }

    /**
     * 获取退款货详情
     * 
     * @return [错误信息, 退货申请对象]
     */
    public Object[] getById(Long memberId, Long id) {
        ReturnApply apply = returnApplyDao.selectById(id);
        if (apply == null || !apply.getMemberId().equals(memberId)) {
            return new Object[] { "退款货申请不存在", null };
        }
        return new Object[] { null, apply };
    }

    /**
     * 取消退款货申请
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String cancelReturn(Long memberId, Long id) {
        ReturnApply apply = returnApplyDao.selectById(id);
        if (apply == null || !apply.getMemberId().equals(memberId)) {
            return "退款货申请不存在";
        }

        // 只有待审核状态可以取消
        if (apply.getStatus() != 0) {
            return "当前状态不允许取消";
        }

        returnApplyDao.deleteById(id);
        return null;
    }

    /**
     * 填写物流信息
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String updateLogistics(Long memberId, Long id, String logisticsCompany, String logisticsNo) {
        ReturnApply apply = returnApplyDao.selectById(id);
        if (apply == null || !apply.getMemberId().equals(memberId)) {
            return "退款货申请不存在";
        }

        // 只有审核通过状态可以填写物流
        if (apply.getStatus() != 1) {
            return "当前状态不允许填写物流";
        }

        apply.setLogisticsCompany(logisticsCompany);
        apply.setLogisticsNo(logisticsNo);
        apply.setUpdateTime(LocalDateTime.now());
        returnApplyDao.updateById(apply);
        return null;
    }

    /**
     * 审核退款货申请（管理端使用）
     * 
     * @param status 退款申请状态: 1-审核通过 2-已完成(退款完成) 3-已拒绝
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String handleReturn(Long id, Integer status, String handleNote) {
        ReturnApply apply = returnApplyDao.selectById(id);
        if (apply == null) {
            return "退款货申请不存在";
        }

        apply.setStatus(status);
        apply.setHandleNote(handleNote);
        apply.setHandleTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());
        returnApplyDao.updateById(apply);

        // 同步更新订单状态
        Order order = orderDao.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderId, apply.getOrderId()));
        if (order != null) {
            if (status == 2) {
                // 退款已完成 -> 订单状态改为"已退款"
                order.setStatus(7);
                order.setUpdateTime(LocalDateTime.now());
                orderDao.updateById(order);
                log.info("订单 {} 状态更新为已退款(7)", apply.getOrderId());
            } else if (status == 3) {
                // 退款被拒绝 -> 恢复订单原状态（如果之前是退款中）
                if (order.getStatus() == 6) {
                    // 恢复为已完成状态（或根据业务逻辑设定）
                    order.setStatus(4); // 已完成
                    order.setUpdateTime(LocalDateTime.now());
                    orderDao.updateById(order);
                    log.info("订单 {} 退款被拒绝，状态恢复为已完成(4)", apply.getOrderId());
                }
            }
        }

        return null;
    }
}

