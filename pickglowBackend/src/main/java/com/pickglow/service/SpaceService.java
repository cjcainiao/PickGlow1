package com.pickglow.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pickglow.domain.entity.Space;
import com.pickglow.domain.entity.User;
import com.pickglow.domain.request.space.SpaceAddRequest;
import com.pickglow.domain.request.space.SpaceQueryRequest;
import com.pickglow.domain.vo.SpaceVO;


public interface SpaceService extends IService<Space> {

    /**
     * 封装空间分页查询条件
     *
     * @param queryRequest 查询字段
     * @return 查询条件
     */
    QueryWrapper<Space> getQueryWrapper(SpaceQueryRequest queryRequest);

    /**
     * Space 转 SpaceVO
     *
     * @param space Space
     * @return SpaceVO
     */
    SpaceVO spaceToSpaceVO(Space space);

    /**
     * SpaceVO 转 Space
     *
     * @param spaceVO SpaceVO
     * @return Space
     */
    Space spaceVOtoSpace(SpaceVO spaceVO);

    /**
     * 获取空间的 VO(处理 UserVO)
     *
     * @param space 空间
     * @return 图片的 VO
     */
    SpaceVO getSpaceVO(Space space);

    /**
     * 分页获取空间的 VO (处理 UserVO)
     *
     * @param spacePage 空间的分页数据
     * @return 空间的 VO
     */
    Page<SpaceVO> getSpaceVOPage(Page<Space> spacePage);

    /**
     * 校验空间权限
     *
     * @param loginUser 登录用户
     * @param space     空间
     */
    void checkSpaceAuth(User loginUser, Space space);

    /**
     * 校验空间数据
     *
     * @param space 空间数据
     * @param add   true: 创建空间, false: 修改空间
     */
    void validSpace(Space space, boolean add);

    /**
     * 根据空间级别填充空间数据
     *
     * @param space 空间
     */
    void fillSpaceBySpaceLevel(Space space);

    /**
     * 创建空间
     *
     * @param request   创建空间请求
     * @param loginUser 登录用户
     * @return 创建的空间ID
     */
    long addSpace(SpaceAddRequest request, User loginUser);
}
