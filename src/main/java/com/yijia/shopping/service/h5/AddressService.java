package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.dao.h5.MemberAddressDao;
import com.yijia.shopping.dao.h5.RegionDao;
import com.yijia.shopping.entity.h5.mysql.MemberAddress;
import com.yijia.shopping.entity.h5.mysql.Region;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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
    private final RegionDao regionDao;

    private static final int MAX_ADDRESS_COUNT = 20;

    /**
     * 计算完整地址
     */
    private void computeFullAddress(MemberAddress address) {
        if (address == null) return;
        StringBuilder fullAddress = new StringBuilder();
        if (StringUtils.hasText(address.getProvinceCode())) {
            Region province = regionDao.selectOne(
                new LambdaQueryWrapper<Region>().eq(Region::getCode, address.getProvinceCode()));
            if (province != null) fullAddress.append(province.getName());
        }
        if (StringUtils.hasText(address.getCityCode())) {
            Region city = regionDao.selectOne(
                new LambdaQueryWrapper<Region>().eq(Region::getCode, address.getCityCode()));
            if (city != null) fullAddress.append(city.getName());
        }
        if (StringUtils.hasText(address.getDistrictCode())) {
            Region district = regionDao.selectOne(
                new LambdaQueryWrapper<Region>().eq(Region::getCode, address.getDistrictCode()));
            if (district != null) fullAddress.append(district.getName());
        }
        if (StringUtils.hasText(address.getAddress())) {
            fullAddress.append(address.getAddress());
        }
        address.setFullAddress(fullAddress.toString());
    }

    /**
     * 获取地址列表
     */
    public List<MemberAddress> getAddressList(Long memberId) {
        List<MemberAddress> addresses = addressDao.selectList(
                new LambdaQueryWrapper<MemberAddress>()
                        .eq(MemberAddress::getMemberId, memberId)
                        .orderByDesc(MemberAddress::getIsDefault)
                        .orderByDesc(MemberAddress::getUpdateTime));
        addresses.forEach(this::computeFullAddress);
        return addresses;
    }

    /**
     * 获取地址详情
     * 
     * @return [错误信息, 地址对象]
     */
    public Object[] getById(Long memberId, Long addressId) {
        MemberAddress address = addressDao.selectById(addressId);
        if (address == null || !address.getMemberId().equals(memberId)) {
            return new Object[] { "地址不存在", null };
        }
        computeFullAddress(address);
        return new Object[] { null, address };
    }

    /**
     * 获取默认地址
     */
    public MemberAddress getDefaultAddress(Long memberId) {
        MemberAddress address = addressDao.selectOne(
                new LambdaQueryWrapper<MemberAddress>()
                        .eq(MemberAddress::getMemberId, memberId)
                        .eq(MemberAddress::getIsDefault, 1));
        computeFullAddress(address);
        return address;
    }

    /**
     * 新增地址
     * 
     * @return [错误信息, 地址对象]
     */
    @Transactional
    public Object[] addAddress(Long memberId, MemberAddress address) {
        // 检查地址数量限制
        Long count = addressDao.selectCount(
                new LambdaQueryWrapper<MemberAddress>()
                        .eq(MemberAddress::getMemberId, memberId));
        if (count >= MAX_ADDRESS_COUNT) {
            return new Object[] { "地址数量已达上限", null };
        }

        address.setMemberId(memberId);
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());

        // 如果是第一个地址或设为默认，处理默认地址逻辑
        if (address.getIsDefault() == null) {
            address.setIsDefault(count == 0 ? 1 : 0);
        }

        if (address.getIsDefault() == 1) {
            clearDefaultAddress(memberId);
        }

        addressDao.insert(address);
        return new Object[] { null, address };
    }

    /**
     * 修改地址
     * 
     * @return [错误信息, 地址对象]
     */
    @Transactional
    public Object[] updateAddress(Long memberId, MemberAddress address) {
        MemberAddress existing = addressDao.selectById(address.getId());
        if (existing == null || !existing.getMemberId().equals(memberId)) {
            return new Object[] { "地址不存在", null };
        }

        // 如果设为默认，先清除其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefaultAddress(memberId);
        }

        address.setMemberId(memberId);
        address.setUpdateTime(LocalDateTime.now());
        addressDao.updateById(address);
        return new Object[] { null, address };
    }

    /**
     * 删除地址
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String deleteAddress(Long memberId, Long addressId) {
        MemberAddress address = addressDao.selectById(addressId);
        if (address == null || !address.getMemberId().equals(memberId)) {
            return "地址不存在";
        }
        addressDao.deleteById(addressId);
        return null;
    }

    /**
     * 设为默认地址
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String setDefault(Long memberId, Long addressId) {
        MemberAddress address = addressDao.selectById(addressId);
        if (address == null || !address.getMemberId().equals(memberId)) {
            return "地址不存在";
        }

        // 清除其他默认
        clearDefaultAddress(memberId);

        // 设置新默?
        address.setIsDefault(1);
        address.setUpdateTime(LocalDateTime.now());
        addressDao.updateById(address);
        return null;
    }

    /**
     * 清除会员的默认地款标?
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
