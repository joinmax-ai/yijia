package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import com.yijia.shopping.dao.h5.MemberAddressDao;
import com.yijia.shopping.entity.h5.MemberAddress;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 收货地址服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AddressService {

    private final MemberAddressDao addressDao;

    private static final int MAX_ADDRESS_COUNT = 20;

    /**
     * 获取地址列表
     */
    public List<MemberAddress> getAddressList(Long memberId) {
        return addressDao.selectList(
                new LambdaQueryWrapper<MemberAddress>()
                        .eq(MemberAddress::getMemberId, memberId)
                        .orderByDesc(MemberAddress::getIsDefault)
                        .orderByDesc(MemberAddress::getUpdateTime));
    }

    /**
     * 获取地址详情
     */
    public MemberAddress getById(Long memberId, Long addressId) {
        MemberAddress address = addressDao.selectById(addressId);
        if (address == null || !address.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        }
        return address;
    }

    /**
     * 获取默认地址
     */
    public MemberAddress getDefaultAddress(Long memberId) {
        return addressDao.selectOne(
                new LambdaQueryWrapper<MemberAddress>()
                        .eq(MemberAddress::getMemberId, memberId)
                        .eq(MemberAddress::getIsDefault, 1));
    }

    /**
     * 新增地址
     */
    @Transactional
    public MemberAddress addAddress(Long memberId, MemberAddress address) {
        // 检查地款数量限制
        Long count = addressDao.selectCount(
                new LambdaQueryWrapper<MemberAddress>()
                        .eq(MemberAddress::getMemberId, memberId));
        if (count >= MAX_ADDRESS_COUNT) {
            throw new BusinessException(ErrorCode.ADDRESS_LIMIT_EXCEED);
        }

        address.setMemberId(memberId);
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());

        // 如果是第款个地款或设为默认，处理默认地址逻辑
        if (address.getIsDefault() == null) {
            address.setIsDefault(count == 0 ? 1 : 0);
        }

        if (address.getIsDefault() == 1) {
            clearDefaultAddress(memberId);
        }

        addressDao.insert(address);
        return address;
    }

    /**
     * 修改地址
     */
    @Transactional
    public MemberAddress updateAddress(Long memberId, MemberAddress address) {
        MemberAddress existing = addressDao.selectById(address.getId());
        if (existing == null || !existing.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        }

        // 如果设为默认，先清除其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefaultAddress(memberId);
        }

        address.setMemberId(memberId);
        address.setUpdateTime(LocalDateTime.now());
        addressDao.updateById(address);
        return address;
    }

    /**
     * 删除地址
     */
    @Transactional
    public void deleteAddress(Long memberId, Long addressId) {
        MemberAddress address = addressDao.selectById(addressId);
        if (address == null || !address.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        }
        addressDao.deleteById(addressId);
    }

    /**
     * 设为默认地址
     */
    @Transactional
    public void setDefault(Long memberId, Long addressId) {
        MemberAddress address = addressDao.selectById(addressId);
        if (address == null || !address.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        }

        // 清除其他默认
        clearDefaultAddress(memberId);

        // 设置新默
        address.setIsDefault(1);
        address.setUpdateTime(LocalDateTime.now());
        addressDao.updateById(address);
    }

    /**
     * 清除会员的默认地款标记
     */
    private void clearDefaultAddress(Long memberId) {
        List<MemberAddress> defaults = addressDao.selectList(
                new LambdaQueryWrapper<MemberAddress>()
                        .eq(MemberAddress::getMemberId, memberId)
                        .eq(MemberAddress::getIsDefault, 1));
        for (MemberAddress addr : defaults) {
            addr.setIsDefault(0);
            addr.setUpdateTime(LocalDateTime.now());
            addressDao.updateById(addr);
        }
    }
}
