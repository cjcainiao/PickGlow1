package com.pickglow.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pickglow.domain.entity.SpaceUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pickglow.domain.request.spaceuser.SpaceUserAddRequest;
import com.pickglow.domain.request.spaceuser.SpaceUserQueryRequest;
import com.pickglow.domain.vo.SpaceUserVO;

import java.util.List;


public interface SpaceUserService extends IService<SpaceUser> {

    /**
     * 获取空间成员包装类
     *
     * @param spaceUser spaceUser
     * @return spaceUserVO
     */
    SpaceUserVO getSpaceUserVO(SpaceUser spaceUser);

    /**
     * 获取空间成员列表包装类
     *
     * @param spaceUserList spaceUserList
     * @return spaceUserVOList
     */
    List<SpaceUserVO> getSpaceUserVOList(List<SpaceUser> spaceUserList);


    /**
     * 校验空间成员
     *
     * @param spaceUser spaceUser
     * @param add       是否是创建公共空间
     */
    void validSpaceUser(SpaceUser spaceUser, boolean add);


    /**
     * 添加空间成员
     *
     * @param request 请求参数
     */
    void addSpaceUser(SpaceUserAddRequest request);

    /**
     * 封装查询条件
     *
     * @param request 查询参数
     * @return 查询条件
     */
    QueryWrapper<SpaceUser> getQueryWrapper(SpaceUserQueryRequest request);

}
