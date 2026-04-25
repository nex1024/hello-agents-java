package com.nex1024.helloagents.learn_03.component;


import com.nex1024.helloagents.learn_03.dto.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/***
 * @author
 * createTime 2026-04-25  18:00
 * description
 */
public class Planner {

    private static final String PLANNER_PROMPT_TEMPLATE = """
            你是一个顶级的AI规划专家。你的任务是将用户提出的复杂问题分解成一个由多个简单步骤组成的行动计划。
                 请确保计划中的每个步骤都是一个独立的、可执行的子任务，并且严格按照逻辑顺序排列。
                 你的输出必须是一个Python列表，其中每个元素都是一个描述子任务的字符串。
            
                 问题: {question}
            
                 请严格按照以下格式输出你的计划，```java与```作为前后缀是必要的:
                 ```java
                 ["步骤1", "步骤2", "步骤3", ...]
                 ```
                 注意：
                 1.步骤数量不固定，请根据问题的复杂程度决定需要多少步
                 2.列表中的 ... 表示可以根据需要任意扩展步骤数量
                 3.每个步骤必须是原子化的、可独立执行的子任务
                 4.步骤之间必须保持严格的逻辑顺序
            """;


    private final HelloAgentsLLM llmClient;

    public Planner(HelloAgentsLLM llmClient) {
        this.llmClient = llmClient;
    }

    public List<String> plan(String question) {
        // 构建提示词（假设 PLANNER_PROMPT_TEMPLATE 是常量）
        String prompt = PLANNER_PROMPT_TEMPLATE.replace("{question}", question);

        // 构建消息列表
        List<Message> messages = new ArrayList<>();
        messages.add(new Message("user", prompt));

        System.out.println("--- 正在生成计划 ---");

        // 使用流式输出获取完整计划
        String responseText = llmClient.think(messages);
        if (responseText == null) {
            responseText = "";
        }

        System.out.println("计划已生成:\n" + responseText);

        // 解析 LLM 输出的列表字符串
        return parsePlan(responseText);
    }

    private List<String> parsePlan(String responseText) {
        try {
            // 匹配 ```python 和 ``` 之间的内容
            Pattern pattern = Pattern.compile("```java\\s*(.*?)\\s*```", Pattern.DOTALL);
            Matcher matcher = pattern.matcher(responseText);

            if (matcher.find()) {
                String planStr = matcher.group(1).trim();
                // 解析 Python 列表格式，例如 "['task1', 'task2']"
                return parsePythonList(planStr);
            }

            System.out.println("解析计划时出错: 未找到 java 代码块");
            System.out.println("原始响应: " + responseText);
            return new ArrayList<>();

        } catch (Exception e) {
            System.out.println("解析计划时发生未知错误: " + e.getMessage());
            System.out.println("原始响应: " + responseText);
            return new ArrayList<>();
        }
    }

    private List<String> parsePythonList(String listStr) {
        List<String> result = new ArrayList<>();

        try {
            // 移除方括号
            listStr = listStr.trim();
            if (listStr.startsWith("[") && listStr.endsWith("]")) {
                listStr = listStr.substring(1, listStr.length() - 1);
            } else {
                return result;
            }

            // 分割字符串（处理带引号的元素）
            List<String> elements = splitPythonListElements(listStr);

            for (String element : elements) {
                element = element.trim();
                // 移除引号
                if ((element.startsWith("\"") && element.endsWith("\"")) ||
                        (element.startsWith("'") && element.endsWith("'"))) {
                    element = element.substring(1, element.length() - 1);
                }
                result.add(element);
            }

        } catch (Exception e) {
            System.out.println("解析列表失败: " + e.getMessage());
        }

        return result;
    }

    private List<String> splitPythonListElements(String listStr) {
        List<String> elements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        char quoteChar = 0;

        for (int i = 0; i < listStr.length(); i++) {
            char c = listStr.charAt(i);

            if (!inQuotes && (c == '"' || c == '\'')) {
                inQuotes = true;
                quoteChar = c;
                current.append(c);
            } else if (inQuotes && c == quoteChar) {
                inQuotes = false;
                current.append(c);
            } else if (!inQuotes && c == ',') {
                // 分割元素
                elements.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }

        // 添加最后一个元素
        if (!current.isEmpty()) {
            elements.add(current.toString());
        }

        return elements;
    }


}
