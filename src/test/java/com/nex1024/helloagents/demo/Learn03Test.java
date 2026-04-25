package com.nex1024.helloagents.demo;

import com.nex1024.helloagents.learn_03.component.HelloAgentsLLM;
import com.nex1024.helloagents.learn_03.agent.PlanAndSolveAgent;
import org.junit.jupiter.api.Test;

/***
 * @author
 * createTime 2026-04-25  17:58
 * description
 */
public class Learn03Test {

    private void initConfig() {
        // 设置大模型相关配置,这里使用 deepseek 也可以更换其他模型,地址:https://platform.deepseek.com/
        System.setProperty("LLM_BASE_URL", "https://api.deepseek.com/v1");
        System.setProperty("LLM_MODEL", "deepseek-chat");
        System.setProperty("LLM_API_KEY", "更换成你自己的KEY");
    }


    @Test
    public void exec(){
        initConfig();
        String baseUrl = System.getProperty("LLM_BASE_URL");
        String model = System.getProperty("LLM_MODEL");
        String apiKey = System.getProperty("LLM_API_KEY");

        // 初始化 LLM 请求工具
        HelloAgentsLLM llmClient = new HelloAgentsLLM(baseUrl, model, apiKey);
        // 初始化 Agent
        PlanAndSolveAgent agent = new PlanAndSolveAgent(llmClient);
        agent.run("一个水果店周一卖出了15个苹果。周二卖出的苹果数量是周一的两倍。周三卖出的数量比周二少了5个。请问这三天总共卖出了多少个苹果？");
    }
}
