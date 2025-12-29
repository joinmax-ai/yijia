package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.h5.ReturnApplyDao;
import com.yijia.shopping.entity.h5.mysql.ReturnApply;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 款货服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReturnService {

    private final ReturnApplyDao returnApplyDao;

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
        return null;
    }
}

