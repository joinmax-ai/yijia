package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.dao.admin.SysDictTypeDao;
import com.yijia.shopping.dao.admin.SysDictDataDao;
import com.yijia.shopping.entity.admin.mysql.SysDictType;
import com.yijia.shopping.entity.admin.mysql.SysDictData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysDictService extends ServiceImpl<SysDictTypeDao, SysDictType> {

    private final SysDictDataDao dictDataDao;

    public List<SysDictData> getDictDataByType(String dictType) {
        return dictDataDao.selectList(
                new LambdaQueryWrapper<SysDictData>()
                        .eq(SysDictData::getDictType, dictType)
                        .eq(SysDictData::getStatus, 1)
                        .orderByAsc(SysDictData::getSort));
    }

    public String getDictLabel(String dictType, String dictValue) {
        SysDictData data = dictDataDao.selectOne(
                new LambdaQueryWrapper<SysDictData>()
                        .eq(SysDictData::getDictType, dictType)
                        .eq(SysDictData::getDictValue, dictValue));
        return data != null ? data.getDictLabel() : "";
    }
}
