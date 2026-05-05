package com.pickglow.manager.auth;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.pickglow.domain.entity.Space;
import com.pickglow.domain.entity.SpaceUser;
import com.pickglow.domain.entity.User;
import com.pickglow.enums.SpaceTypeEnum;
import com.pickglow.enums.SpaceUserRoleEnum;
import com.pickglow.manager.auth.model.SpaceUserAuthConfig;
import com.pickglow.manager.auth.model.SpaceUserRole;
import com.pickglow.service.SpaceUserService;
import com.pickglow.service.UserService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 空间成员权限管理
 */
@Component
public class SpaceUserAuthManager {
    @Resource
    private UserService userService;
    @Resource
    private SpaceUserService spaceUserService;

    private static final SpaceUserAuthConfig SPACE_USER_AUTH_CONFIG;

    static {
        // 读取配置文件
        String json = ResourceUtil.readUtf8Str("biz/spaceUserAuthConfig.json");
        // 转换为对象
        SPACE_USER_AUTH_CONFIG = JSONUtil.toBean(json, SpaceUserAuthConfig.class);
    }

    /**
     * 根据角色获取权限
     *
     * @param spaceUserRole viewer/editor/admin
     * @return 权限列表
     */
    public List<String> getPermissionsByRole(String spaceUserRole) {
        if (StrUtil.isBlank(spaceUserRole)) {
            return Collections.emptyList();
        }
        // 获取角色对应的权限
        SpaceUserRole role = SPACE_USER_AUTH_CONFIG.getRoles().stream()
                .filter(userRole -> userRole.getKey().equals(spaceUserRole))
                .findFirst()
                .orElse(null);
        return role == null ? Collections.emptyList() : role.getPermissions();
    }

    /**
     * 获取权限列表
     *
     * @param space     空间
     * @param loginUser 登录用户
     * @return 权限列表
     */
    public List<String> getPermissionList(Space space, User loginUser) {
        // 未登录, 无权限
        if (loginUser == null) {
            return Collections.emptyList();
        }
        // 获取管理员权限
        List<String> ADMIN_PERMISSIONS = this.getPermissionsByRole(SpaceUserRoleEnum.ADMIN.getValue());
        if (space == null) {
            // 公共图库, 管理员有权限操作
            if (userService.isAdmin(loginUser)) {
                return ADMIN_PERMISSIONS;
            }
            return Collections.emptyList();
        }
        SpaceTypeEnum spaceTypeEnum = SpaceTypeEnum.getEnumByValue(space.getSpaceType());
        if (spaceTypeEnum == null) {
            return Collections.emptyList();
        }
        // 根据空间类型获取对应权限
        switch (spaceTypeEnum) {
            case PRIVATE:
                // 私有空间, 仅本人或管理员有权限
                if (loginUser.getId().equals(space.getUserId()) || userService.isAdmin(loginUser)) {
                    return ADMIN_PERMISSIONS;
                } else {
                    return Collections.emptyList();
                }
            case TEAM:
                // 团队空间, 获取角色和权限
                SpaceUser spaceUser = spaceUserService.lambdaQuery()
                        .eq(SpaceUser::getSpaceId, space.getId())
                        .eq(SpaceUser::getUserId, loginUser.getId())
                        .one();
                if (spaceUser == null) {
                    return Collections.emptyList();
                } else {
                    // 返回空间用户角色对应的权限
                    return this.getPermissionsByRole(spaceUser.getSpaceRole());
                }
        }
        return Collections.emptyList();
    }
}
