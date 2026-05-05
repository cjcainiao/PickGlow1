package com.pickglow.domain.request.user;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户更新请求(admin)
 */
@Data
public class UserUpdateRequest implements Serializable {

    /**
     * 用户 id
     */
    private Long id;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 简介
     */
    private String userProfile;

    /**
     * 用户角色: user/admin
     */
    private String userRole;

    private static final long serialVersionUID = 1L;
}
