package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.dao.h5.MemberDao;
import com.yijia.shopping.entity.h5.mysql.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.yijia.shopping.common.service.UserCacheService;

/**
 * 前台会员服务
 */
@Service
@RequiredArgsConstructor
public class MemberService extends ServiceImpl<MemberDao, Member> {

    private final UserCacheService userCacheService;

    public Member getByUsername(String username) {
        return lambdaQuery().eq(Member::getUsername, username).one();
    }

    public Member getByPhone(String phone) {
        return lambdaQuery().eq(Member::getPhone, phone).one();
    }

    @Override
    public boolean updateById(Member entity) {
        boolean result = super.updateById(entity);
        if (result) {
            Member updated = getById(entity.getId());
            if (updated != null) {
                userCacheService.cacheMember(updated);
            }
        }
        return result;
    }
}

