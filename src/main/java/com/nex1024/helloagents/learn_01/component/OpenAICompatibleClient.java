package com.nex1024.helloagents.learn_01.component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.nex1024.helloagents.util.HttpUtils;

import java.util.Map;

/***
 * @author
 * createTime 2026-04-24  19:47
 * description
 */
public class OpenAICompatibleClient {

    private final String model;
    private final String apiKey;
    private final String baseUrl;
    private final ObjectMapper mapper;

    public OpenAICompatibleClient(String baseUrl, String model, String apiKey) {
        this.model = model;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.mapper = new ObjectMapper();
    }

    public String generate(String prompt, String systemPrompt) {
        System.out.println("正在调用大语言模型...");
        try {
            // 构建请求头
            Map<String, String> headers = Map.of("Authorization", "Bearer " + apiKey,
                    "Content-Type", "application/json");

            // 构建请求体
            ObjectNode root = mapper.createObjectNode();
            root.put("model", model);
            root.put("stream", false);

            ArrayNode messages = root.putArray("messages");
            messages.addObject().put("role", "system").put("content", systemPrompt);
            messages.addObject().put("role", "user").put("content", prompt);

            // 发起请求
            String response = HttpUtils.postJson(baseUrl + "/chat/completions", root, headers);
            // 解析响应
            String answer = mapper.readTree(response)
                    .path("choices").path(0).path("message").path("content").asText();
            System.out.println("大语言模型响应成功。");
            return answer;
        } catch (Exception e) {
            System.err.println("调用LLM API时发生错误: " + e.getMessage());
            return "错误:调用语言模型服务时出错。";
        }
    }

}
