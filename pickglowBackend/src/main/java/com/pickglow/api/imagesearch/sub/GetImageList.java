package com.pickglow.api.imagesearch.sub;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.pickglow.api.imagesearch.domain.ImageSearchResult;
import com.pickglow.enums.ErrorCode;
import com.pickglow.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 获取图片列表(step 3)
 */
@Slf4j
public class GetImageList {

    /**
     * 获取图片列表
     *
     * @param url step2 的获取图片列表页面地址
     * @return 图片列表
     */
    public static List<ImageSearchResult> getImageList(String url) {
        try {
            // 发起 GET 请求
            HttpResponse response = HttpUtil.createGet(url).execute();
            // 获取响应内容
            int statusCode = response.getStatus();
            String body = response.body();
            // 处理响应
            if (statusCode == 200) {
                // 解析 JSON 数据并处理
                return processResponse(body);
            } else {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "接口调用失败");
            }
        } catch (Exception e) {
            log.error("获取图片列表失败", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "获取图片列表失败");
        }
    }

    /**
     * 处理接口响应内容
     *
     * @param responseBody 接口返回的JSON字符串
     */
    private static List<ImageSearchResult> processResponse(String responseBody) {
        // 解析响应对象
        JSONObject jsonObject = new JSONObject(responseBody);
        if (!jsonObject.containsKey("data")) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未获取到图片列表");
        }
        JSONObject data = jsonObject.getJSONObject("data");
        if (!data.containsKey("list")) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未获取到图片列表");
        }
        JSONArray list = data.getJSONArray("list");
        return JSONUtil.toList(list, ImageSearchResult.class);
    }
    public static void main(String[] args) {
        /*
          URL: step2 测试成功返回图片列表页面地址 URL
         */
        String url = "https://graph.baidu.com/ajax/pcsimi?carousel=503&entrance=GENERAL&extUiData%5BisLogoShow%5D=1&inspire=general_pc&limit=30&next=2&render_type=card&session_id=6128834160299585366&sign=121848e6ae687768eabc801752634655&tk=44b2d&tpl_from=pc";
        List<ImageSearchResult> imageList = getImageList(url);
        System.out.println("搜索成功" + imageList);
    }
}
