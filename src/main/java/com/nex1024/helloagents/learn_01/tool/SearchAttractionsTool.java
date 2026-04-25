package com.nex1024.helloagents.learn_01.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nex1024.helloagents.learn_01.component.TavilyClient;
import org.springframework.util.StringUtils;

import java.util.Map;

/***
 * @author
 * createTime 2026-04-25  10:22
 * description 景点推荐工具
 */
public class SearchAttractionsTool implements Tool {

    @Override
    public String execute(Map<String, String> args) {
        String cityName = args.get("cityName");
        if (cityName == null) {
            return "错误: 缺少城市参数";
        }
        String weather = args.get("weather");
        if (weather == null) {
            return "错误: 缺少天气参数";
        }
        return getAttraction(cityName, weather);
    }

    /**
     * 根据城市和天气，使用 Tavily Search API搜索并返回优化后的景点推荐。
     *
     * @param cityName 城市名称
     * @param weather  天气
     * @return 景点推荐
     */
    private String getAttraction(String cityName, String weather) {
        //  从环境变量中读取 API 密钥
        String apiKey = System.getProperty("TAVILY_API_KEY");

        if (!StringUtils.hasText(apiKey)) {
            return "错误:未配置  TAVILY_API_KEY 环境变量。";
        }
        //  初始化 Tavily 客户端
        TavilyClient tavilyClient = new TavilyClient(apiKey);
        // 构造一个精确的查询
        String query = String.format("'%s' 在'%s'天气下最值得去的旅游景点推荐及理由,请用中文回答", cityName, weather);
        // 调用API，includeAnswer = True 会返回一个综合性的回答 answer 字段
        String response = null;
        try {
            response = tavilyClient.search(query, true);
        } catch (Exception e) {
            return "错误:执行 tavily 搜索时出现问题 " + e.getMessage();
        }
        System.out.println(response);

        // 解析 JSON 响应
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonResponse = null;
        try {
            jsonResponse = mapper.readTree(response);
        } catch (Exception e) {
            return "错误:执行 tavily 搜索时出现问题 " + e.getMessage();
        }
        // Tavily返回的结果已经非常干净，可以直接使用
        // response['answer'] 是一个基于所有搜索结果的总结性回答
        if (jsonResponse.has("answer") && !jsonResponse.get("answer").isNull()) {
            return jsonResponse.get("answer").asText();
        }
        // 如果没有综合性回答，则格式化原始结果
        StringBuilder sb = new StringBuilder();
        JsonNode results = jsonResponse.get("results");
        if (results != null && results.isArray()) {
            for (JsonNode result : results) {
                sb.append("- ").append(result.get("title").asText())
                        .append(": ").append(result.get("content").asText())
                        .append("\n");
            }
        }
        if (sb.isEmpty()) {
            return "抱歉，没有找到相关的旅游景点推荐";
        }
        return "根据搜索，为您找到以下信息:\n " + sb;
    }
}
