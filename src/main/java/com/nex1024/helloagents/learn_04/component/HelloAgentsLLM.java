package com.nex1024.helloagents.learn_04.component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.nex1024.helloagents.learn_04.dto.Message;
import com.nex1024.helloagents.util.HttpUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/***
 * @author
 * createTime 2026-04-24  19:47
 * description
 */
@Slf4j
public class HelloAgentsLLM {

    private final String model;
    private final String apiKey;
    private final String baseUrl;
    private final ObjectMapper mapper;

    public HelloAgentsLLM(String baseUrl, String model, String apiKey) {
        this.model = model;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.mapper = new ObjectMapper();
    }


    public String think(List<Message> messageList) {
        try {
            System.out.println(String.format("\uD83E\uDDE0 正在调用 %s 模型...",model));
            // 构建请求头
            Map<String, String> headers = Map.of("Authorization", "Bearer " + apiKey,
                    "Content-Type", "application/json");
            // 构建请求体
            ObjectNode root = mapper.createObjectNode();
            root.put("model", model);
            root.put("stream", false);

            ArrayNode messages = root.putArray("messages");
            for (Message message : messageList) {
                messages.addObject().put("role", message.getRole()).put("content", message.getContent());
            }
            // 发起请求
            String response = HttpUtils.postJson(baseUrl + "/chat/completions", root, headers);
            // 解析响应
            String answer = mapper.readTree(response)
                    .path("choices").path(0).path("message").path("content").asText();
            System.out.println(answer);
            return answer;
        } catch (Exception e) {
            log.error("LLM 调用失败", e);
            return "调用失败: " + e.getMessage();
        }
    }
}
