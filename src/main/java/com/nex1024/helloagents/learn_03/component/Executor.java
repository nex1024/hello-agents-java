package com.nex1024.helloagents.learn_03.component;

import com.nex1024.helloagents.learn_03.dto.Message;

import java.util.ArrayList;
import java.util.List;

/***
 * @author
 * createTime 2026-04-25  17:59
 * description
 */
public class Executor {
    private static final String EXECUTOR_PROMPT_TEMPLATE = """
            你是一位顶级的AI执行专家。你的任务是严格按照给定的计划，一步步地解决问题。
            你将收到原始问题、完整的计划、以及到目前为止已经完成的步骤和结果。
            请你专注于解决“当前步骤”，并仅输出该步骤的最终答案，不要输出任何额外的解释或对话。
            
            # 原始问题:
            {question}
            
            # 完整计划:
            {plan}
            
            # 历史步骤与结果:
            {history}
            
            # 当前步骤:
            {current_step}
            
            请仅输出针对“当前步骤”的回答:
            """;

    private final HelloAgentsLLM llmClient;

    public Executor(HelloAgentsLLM llmClient) {
        this.llmClient = llmClient;
    }

    public String execute(String question, List<String> plan) {
        StringBuilder history = new StringBuilder();
        String finalAnswer = "";

        System.out.println("\n--- 正在执行计划 ---");
        for (int i = 0; i < plan.size(); i++) {
            int stepNum = i + 1;
            String step = plan.get(i);

            System.out.printf("\n-> 正在执行步骤 %d/%d: %s%n", stepNum, plan.size(), step);

            // 构建 prompt
            String historyStr = history.length() == 0 ? "无" : history.toString();
            String prompt = EXECUTOR_PROMPT_TEMPLATE
                    .replace("{question}", question)
                    .replace("{plan}", plan.toString())
                    .replace("{history}", historyStr)
                    .replace("{current_step}", step);

            // 构建 messages
            List<Message> messages = new ArrayList<>();
            messages.add(new Message("user", prompt));

            // 调用 LLM
            String responseText = llmClient.think(messages);
            if (responseText == null) {
                responseText = "";
            }

            // 更新历史
            history.append(String.format("步骤 %d: %s%n结果: %s%n%n", stepNum, step, responseText));
            finalAnswer = responseText;

            System.out.printf(" 步骤 %d 已完成，结果: %s%n", stepNum, finalAnswer);
        }

        return finalAnswer;
    }


}
