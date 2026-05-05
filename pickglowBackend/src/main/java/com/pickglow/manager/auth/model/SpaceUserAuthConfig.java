package com.pickglow.manager.auth.model;

import lombok.Data;

import java.util.List;

/**
 * 权限配置类
 */
@Data
public class SpaceUserAuthConfig {

    /**
     * 用户权限列表
     */
    private List<SpaceUserPermission> permissions;

    /**
     * 用户角色列表
     */
    private List<SpaceUserRole> roles;
}
