package com.pickglow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pickglow.domain.entity.Space;
import com.pickglow.domain.entity.User;
import com.pickglow.domain.request.space.analyze.*;
import com.pickglow.domain.response.*;

import java.util.List;


public interface SpaceAnalyzeService extends IService<Space> {

    /**
     * 空间大小使用分析
     *
     * @param request   请求参数
     * @param loginUser 登录用户
     * @return 响应结果
     */
    SpaceUsageAnalyzeResponse getSpaceUsageAnalyze(SpaceUsageAnalyzeRequest request, User loginUser);

    /**
     * 空间图片分类分析
     *
     * @param request   请求参数
     * @param loginUser 登录用户
     * @return 响应结果
     */
    List<SpaceCategoryAnalyzeResponse> getSpaceCategoryAnalyze(SpaceCategoryAnalyzeRequest request, User loginUser);

    /**
     * 获取空间图片标签分析
     *
     * @param request   获取空间图片标签分析请求
     * @param loginUser 登录用户
     * @return 图片标签分析结果
     */
    List<SpaceTagAnalyzeResponse> getSpaceTagAnalyze(SpaceTagAnalyzeRequest request, User loginUser);

    /**
     * 空间内图片大小分析
     *
     * @param request   图片大小分析请求
     * @param loginUser 当前登录用户
     * @return 图片大小分析结果
     */
    List<SpaceSizeAnalyzeResponse> getSpaceSizeAnalyze(SpaceSizeAnalyzeRequest request, User loginUser);

    /**
     * 用户上传行为分析
     *
     * @param request   获取空间用户分析请求
     * @param loginUser 登录用户
     * @return 用户分析结果
     */
    List<SpaceUserAnalyzeResponse> getSpaceUserAnalyze(SpaceUserAnalyzeRequest request, User loginUser);

    /**
     * 空间使用排行分析
     *
     * @param request   获取空间使用排行请求
     * @param loginUser 登录用户
     * @return 空间排名
     */
    List<Space> getSpaceRankAnalyze(SpaceRankAnalyzeRequest request, User loginUser);
}
