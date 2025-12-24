package com.yijia.shopping.entity.h5.dto;

import lombok.Data;

/**
 * 会员相关DTO
 */
public class MemberDTO {

    /**
     * 更新会员信息请求
     */
    @Data
    public static class UpdateInfoRequest {
        /** 昵称 */
        private String nickname;
        /** 头像 */
        private String avatar;
        /** 邮箱 */
        private String email;
    }

    /**
     * 修改密码请求
     */
    @Data
    public static class UpdatePasswordRequest {
        /** 原密码 */
        private String oldPassword;
        /** 新密码 */
        private String newPassword;
    }
}
