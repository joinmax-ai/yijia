package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import com.yijia.shopping.dao.h5.ReturnApplyDao;
import com.yijia.shopping.entity.h5.ReturnApply;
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
     * 申请款
     */
    @Transactional
    public ReturnApply applyReturn(Long memberId, ReturnApply apply) {
        // 检查是否已存在款货申
        ReturnApply existing = returnApplyDao.selectOne(
                new LambdaQueryWrapper<ReturnApply>()
                        .eq(ReturnApply::getMemberId, memberId)
                        .eq(ReturnApply::getOrderId, apply.getOrderId())
                        .eq(ReturnApply::getOrderItemId, apply.getOrderItemId())
                        .in(ReturnApply::getStatus, 0, 1) // 待审核或审核通过
        );
        if (existing != null) {
            throw new BusinessException(ErrorCode.RETURN_ALREADY_EXISTS);
        }

        apply.setMemberId(memberId);
        apply.setStatus(0); // 待审
        apply.setCreateTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());
        returnApplyDao.insert(apply);
        return apply;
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
     * 获取款货详
     */
    public ReturnApply getById(Long memberId, Long id) {
        ReturnApply apply = returnApplyDao.selectById(id);
        if (apply == null || !apply.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.RETURN_NOT_FOUND);
        }
        return apply;
    }

    /**
     * 取消款货申
     */
    @Transactional
    public void cancelReturn(Long memberId, Long id) {
        ReturnApply apply = returnApplyDao.selectById(id);
        if (apply == null || !apply.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.RETURN_NOT_FOUND);
        }

        // 只有待审核状态可以取
        if (apply.getStatus() != 0) {
            throw new BusinessException(ErrorCode.RETURN_STATUS_ERROR);
        }

        returnApplyDao.deleteById(id);
    }

    /**
     * 填写物流信息
     */
    @Transactional
    public void updateLogistics(Long memberId, Long id, String logisticsCompany, String logisticsNo) {
        ReturnApply apply = returnApplyDao.selectById(id);
        if (apply == null || !apply.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.RETURN_NOT_FOUND);
        }

        // 只有审核通过状态可以填写物
        if (apply.getStatus() != 1) {
            throw new BusinessException(ErrorCode.RETURN_STATUS_ERROR);
        }

        apply.setLogisticsCompany(logisticsCompany);
        apply.setLogisticsNo(logisticsNo);
        apply.setUpdateTime(LocalDateTime.now());
        returnApplyDao.updateById(apply);
    }

    /**
     * 审核款货申请（管理端使用）
     */
    @Transactional
    public void handleReturn(Long id, Integer status, String handleNote) {
        ReturnApply apply = returnApplyDao.selectById(id);
        if (apply == null) {
            throw new BusinessException(ErrorCode.RETURN_NOT_FOUND);
        }

        apply.setStatus(status);
        apply.setHandleNote(handleNote);
        apply.setHandleTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());
        returnApplyDao.updateById(apply);
    }
}
