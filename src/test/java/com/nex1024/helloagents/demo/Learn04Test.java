package com.nex1024.helloagents.demo;


import com.nex1024.helloagents.learn_04.component.HelloAgentsLLM;
import com.nex1024.helloagents.learn_04.agent.ReflectionAgent;
import org.junit.jupiter.api.Test;

/***
 * @author
 * createTime 2026-04-25  17:58
 * description
 */
public class Learn04Test {

    private void initConfig() {
        // 设置大模型相关配置,这里使用 deepseek 也可以更换其他模型,地址:https://platform.deepseek.com/
        System.setProperty("LLM_BASE_URL", "https://api.deepseek.com/v1");
        System.setProperty("LLM_MODEL", "deepseek-chat");
        System.setProperty("LLM_API_KEY", "请替换成你自己的key");
    }


    @Test
    public void exec() {
        initConfig();
        String baseUrl = System.getProperty("LLM_BASE_URL");
        String model = System.getProperty("LLM_MODEL");
        String apiKey = System.getProperty("LLM_API_KEY");

        // 初始化 LLM 请求工具
        HelloAgentsLLM llmClient = new HelloAgentsLLM(baseUrl, model, apiKey);
        // 初始化 Agent
        ReflectionAgent agent = new ReflectionAgent(llmClient);
        agent.run("编写一个Python函数，找出1到n之间所有的素数 (prime numbers)。");
    }
}
