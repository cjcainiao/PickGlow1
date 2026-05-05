package com.pickglow.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pickglow.domain.entity.Space;
import com.pickglow.domain.entity.SpaceUser;
import com.pickglow.domain.entity.User;
import com.pickglow.domain.request.space.SpaceAddRequest;
import com.pickglow.domain.request.space.SpaceQueryRequest;
import com.pickglow.domain.vo.SpaceVO;
import com.pickglow.domain.vo.UserVO;
import com.pickglow.enums.ErrorCode;
import com.pickglow.enums.SpaceLevelEnum;
import com.pickglow.enums.SpaceTypeEnum;
import com.pickglow.enums.SpaceUserRoleEnum;
import com.pickglow.exception.BusinessException;
import com.pickglow.mapper.SpaceMapper;
import com.pickglow.service.SpaceService;
import com.pickglow.service.SpaceUserService;
import com.pickglow.service.UserService;
import com.pickglow.utils.ThrowUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class SpaceServiceImpl extends ServiceImpl<SpaceMapper, Space> implements SpaceService {
    private final UserService userService;
    private final TransactionTemplate transactionTemplate;
    private final SpaceUserService spaceUserService;

    /**
     * 封装空间分页查询条件
     *
     * @param queryRequest 查询字段
     * @return 查询条件
     */
    @Override
    public QueryWrapper<Space> getQueryWrapper(SpaceQueryRequest queryRequest) {
        QueryWrapper<Space> wrapper = new QueryWrapper<>();
        // 1. 为空直接返回
        if (queryRequest == null) {
            return wrapper;
        }
        // 2. 取出所有字段
        Long id = queryRequest.getId();
        Long userId = queryRequest.getUserId();
        String spaceName = queryRequest.getSpaceName();
        Integer spaceLevel = queryRequest.getSpaceLevel();
        Integer spaceType = queryRequest.getSpaceType();
        String sortField = queryRequest.getSortField();
        String sortOrder = queryRequest.getSortOrder();
        // 3. 封装查询条件
        wrapper.eq(ObjUtil.isNotEmpty(id), "id", id);
        wrapper.eq(ObjUtil.isNotEmpty(userId), "user_id", userId);
        wrapper.like(StrUtil.isNotBlank(spaceName), "space_name", spaceName);
        wrapper.eq(ObjUtil.isNotEmpty(spaceLevel), "space_level", spaceLevel);
        wrapper.eq(ObjUtil.isNotEmpty(spaceType), "space_type", spaceType);
        // 4. 排序
        wrapper.orderBy(StrUtil.isNotBlank(sortField), sortOrder.equals("ascend"), sortField);
        // 5. 返回结果
        return wrapper;
    }

    /**
     * Space 转 SpaceVO
     *
     * @param space Space
     * @return SpaceVO
     */
    @Override
    public SpaceVO spaceToSpaceVO(Space space) {
        if (ObjUtil.isNull(space)) {
            return null;
        }
        SpaceVO spaceVO = new SpaceVO();
        BeanUtil.copyProperties(space, spaceVO);
        return spaceVO;
    }

    /**
     * SpaceVO 转 Space
     *
     * @param spaceVO SpaceVO
     * @return Space
     */
    @Override
    public Space spaceVOtoSpace(SpaceVO spaceVO) {
        if (ObjUtil.isNull(spaceVO)) {
            return null;
        }
        Space space = new Space();
        BeanUtil.copyProperties(spaceVO, space);
        return space;
    }

    /**
     * 获取空间的 VO(处理 UserVO)
     *
     * @param space 空间
     * @return 图片的 VO
     */
    @Override
    public SpaceVO getSpaceVO(Space space) {
        ThrowUtils.throwIf(ObjUtil.isNull(space), ErrorCode.NOT_FOUND_ERROR);
        // 1. 获取 SpaceVO
        SpaceVO spaceVO = this.spaceToSpaceVO(space);
        // 2. 关联查询
        Long userId = spaceVO.getUserId();
        if (userId != null && userId > 0) {
            User user = userService.getById(userId);
            UserVO userVO = userService.getUserVO(user);
            spaceVO.setUser(userVO);
        }
        return spaceVO;
    }

    /**
     * 分页获取空间的 VO (处理 UserVO)
     *
     * @param spacePage 空间的分页数据
     * @return 空间的 VO
     */
    @Override
    public Page<SpaceVO> getSpaceVOPage(Page<Space> spacePage) {
        List<Space> spaceList = spacePage.getRecords();
        // 构造 Page<SpaceVO>
        Page<SpaceVO> spaceVOPage = new Page<>(spacePage.getCurrent(), spacePage.getSize(), spacePage.getTotal());
        if (CollUtil.isEmpty(spaceList)) {
            return spaceVOPage;
        }
        // 获取 List<SpaceVO>
        List<SpaceVO> spaceVOList = spaceList.stream().map(this::getSpaceVO).collect(Collectors.toList());
        // 关联查询用户信息
        // 1. 获取用户 id 集合
        Set<Long> userIdSet = spaceList.stream().map(Space::getUserId).collect(Collectors.toSet());
        // 2. 获取用户集合
        List<User> userList = userService.listByIds(userIdSet);
        // 3. (userId, User) 进行分组
        Map<Long, List<User>> userMap = userList.stream().collect(Collectors.groupingBy(User::getId));
        // 4. 遍历填充数据
        spaceVOList.forEach(spaceVO -> {
            Long userId = spaceVO.getUserId();
            User user = null;
            if (userMap.containsKey(userId)) {
                user = userMap.get(userId).get(0);
            }
            spaceVO.setUser(userService.getUserVO(user));
        });
        spaceVOPage.setRecords(spaceVOList);
        return spaceVOPage;
    }

    /**
     * 校验空间权限
     *
     * @param loginUser 登录用户
     * @param space     空间
     */
    @Override
    public void checkSpaceAuth(User loginUser, Space space) {
        // 仅本人或管理员可编辑
        if (!space.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
    }

    /**
     * 校验空间数据
     *
     * @param space 空间数据
     * @param add   true: 创建空间, false: 修改空间
     */
    @Override
    public void validSpace(Space space, boolean add) {
        ThrowUtils.throwIf(space == null, ErrorCode.PARAMS_ERROR);
        String spaceName = space.getSpaceName();
        Integer spaceLevel = space.getSpaceLevel();
        Integer spaceType = space.getSpaceType();
        SpaceLevelEnum spaceLevelEnum = SpaceLevelEnum.getEnumByValue(spaceLevel);
        SpaceTypeEnum spaceTypeEnum = SpaceTypeEnum.getEnumByValue(spaceType);
        // 创建空间
        if (BooleanUtil.isTrue(add)) {
            // 1. 空间名称不能为空
            if (StrUtil.isBlank(spaceName)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间名称不能为空");
            }
            // 2. 空间级别不能为空
            if (spaceLevelEnum == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间级别不能为空");
            }
            // 3. 空间类型不能为空
            if (spaceTypeEnum == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间类型不能为空");
            }
        } else { // 修改空间
            // 1. 空间名称不能超过 30
            if (StrUtil.isNotBlank(spaceName) && spaceName.length() > 30) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间名称过长");
            }
            // 2. 空间级别判断
            if (spaceLevel != null && spaceLevelEnum == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间级别错误");
            }
            // 3. 空间类型判断
            if (spaceType != null && spaceTypeEnum == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间类型错误");
            }
        }
    }

    /**
     * 根据空间级别填充空间数据
     *
     * @param space 空间
     */
    @Override
    public void fillSpaceBySpaceLevel(Space space) {
        ThrowUtils.throwIf(space == null, ErrorCode.PARAMS_ERROR);
        Integer spaceLevel = space.getSpaceLevel();
        SpaceLevelEnum spaceLevelEnum = SpaceLevelEnum.getEnumByValue(spaceLevel);
        if (spaceLevelEnum != null) {
            long maxSize = spaceLevelEnum.getMaxSize();
            if (space.getMaxSize() == null) {
                space.setMaxSize(maxSize);
            }
            long maxCount = spaceLevelEnum.getMaxCount();
            if (space.getMaxCount() == null) {
                space.setMaxCount(maxCount);
            }
        }
    }

    /**
     * 创建空间
     *
     * @param request   创建空间请求
     * @param loginUser 登录用户
     * @return 创建的空间ID
     */
    @Override
    public long addSpace(SpaceAddRequest request, User loginUser) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);
        // 1. 属性拷贝
        Space space = new Space();
        BeanUtil.copyProperties(request, space);
        // 2. 数据校验
        if (StrUtil.isBlank(space.getSpaceName())) {
            space.setSpaceName("未命名空间");
        }
        if (space.getSpaceLevel() == null) {
            space.setSpaceLevel(SpaceLevelEnum.COMMON.getValue());
        }
        if (space.getSpaceType() == null) {
            space.setSpaceType(SpaceTypeEnum.PRIVATE.getValue());
        }
        // 3. 填充空间数据
        this.fillSpaceBySpaceLevel(space);
        // 4. 校验参数
        this.validSpace(space, true);
        // 5. 校验权限
        space.setUserId(loginUser.getId());
        if (!SpaceLevelEnum.COMMON.getValue().equals(space.getSpaceLevel()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限创建空间");
        }
        // 6. 控制一个用户只能创建一个私人空间
        final String LOCK = String.valueOf(loginUser.getId()).intern();
        synchronized (LOCK) {
            transactionTemplate.execute(status -> {
                // 判断是否创建过
                if (!userService.isAdmin(loginUser)) {
                    boolean exists = this.lambdaQuery()
                            .eq(Space::getUserId, loginUser.getId())
                            .eq(Space::getSpaceType, space.getSpaceType())
                            .exists();
                    if (exists) {
                        throw new BusinessException(ErrorCode.OPERATION_ERROR, "每个用户每类空间仅能创建一个");
                    }
                }
                // 创建空间
                boolean saved = this.save(space);
                if (!saved) {
                    throw new BusinessException(ErrorCode.OPERATION_ERROR, "创建空间失败");
                }
                // 如果是团队空间, 就需要新增一个团队空间用户(自己也算是团队空间的一员, 并且空间创建人就是空间管理员)
                if (ObjUtil.equals(SpaceTypeEnum.TEAM.getValue(), request.getSpaceType())) {
                    SpaceUser spaceUser = SpaceUser.builder()
                            .spaceId(space.getId())
                            .userId(loginUser.getId())
                            .spaceRole(SpaceUserRoleEnum.ADMIN.getValue())
                            .build();
                    boolean result = spaceUserService.save(spaceUser);
                    ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "创建空间失败");
                }
                return space.getId();
            });
            return Optional.ofNullable(space.getId()).orElse(-1L);
        }
    }
}




