package com.nex1024.helloagents.learn_01.component;

import com.nex1024.helloagents.util.HttpUtils;

/***
 * @author
 * createTime 2026-04-24  19:04
 * description Tavily 是一个为 AI 应用打造的搜索引擎， 提供了免费套餐（每月1000次查询）
 */
public class TavilyClient {

    private static final String TAVILY_API_URL = "https://api.tavily.com/search";

    private final String apiKey;

    public TavilyClient(String apiKey) {
        this.apiKey = apiKey;
    }


    public String search(String query, boolean includeAnswer) throws Exception {
        // 构建请求体
        String requestBody = String.format(
                "{\"api_key\":\"%s\", \"query\":\"%s\", \"search_depth\":\"basic\", \"include_answer\":%b, \"max_results\":5}",
                apiKey, query, includeAnswer
        );
        // 发送请求
        return HttpUtils.postRaw(TAVILY_API_URL, "application/json", requestBody);
    }
}
