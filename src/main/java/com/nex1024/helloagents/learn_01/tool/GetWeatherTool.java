package com.nex1024.helloagents.learn_01.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nex1024.helloagents.util.HttpUtils;

import java.util.Map;

/***
 * @author
 * createTime 2026-04-25  10:21
 * description 获取天气工具类
 *
 */
public class GetWeatherTool implements Tool {


    @Override
    public String execute(Map<String, String> args) {
        String cityName = args.get("cityName");
        if (cityName == null) {
            return "错误: 缺少城市参数";
        }
        return getWeather(cityName);
    }


    /**
     * 获取指定城市天气
     *
     * @param cityName 城市名称
     */
    private String getWeather(String cityName) {
        // 获取 天气 url
        String url = String.format("https://wttr.in/%s?format=j1", cityName);
        // 发起网络请求
        String result = null;
        try {
            result = HttpUtils.get(url);
        } catch (Exception e) {
            return "错误:查询天气时遇到网络问题";
        }

        // 解析返回的 JSON 数据
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(result);
            // 提取当前天气状况
            JsonNode currentCondition = root.path("current_condition").get(0);
            String condition = currentCondition.path("weatherDesc").get(0).path("value").asText();
            String tempC = currentCondition.path("temp_C").asText();
            // 格式化成自然语言返回
            return String.format("%s当前天气:%s，气温%s摄氏度", cityName, condition, tempC);
        } catch (Exception e) {
            return "错误:解析天气数据失败，可能是城市名称无效";
        }
    }

}
