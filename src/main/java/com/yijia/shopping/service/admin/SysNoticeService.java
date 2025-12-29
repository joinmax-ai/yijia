package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.dao.admin.SysNoticeDao;
import com.yijia.shopping.entity.admin.mysql.SysNotice;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SysNoticeService extends ServiceImpl<SysNoticeDao, SysNotice> {

    public Page<SysNotice> listNotices(Integer pageNo, Integer pageSize, Integer noticeType) {
        Page<SysNotice> page = new Page<>(pageNo, pageSize);
        return lambdaQuery()
                .eq(noticeType != null, SysNotice::getNoticeType, noticeType)
                .orderByDesc(SysNotice::getCreateTime)
                .page(page);
    }
}
