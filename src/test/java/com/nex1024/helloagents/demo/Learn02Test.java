package com.nex1024.helloagents.demo;

import com.nex1024.helloagents.learn_02.agent.ReActAgent;
import com.nex1024.helloagents.learn_02.component.HelloAgentsLLM;
import com.nex1024.helloagents.learn_02.tool.SearchTool;
import com.nex1024.helloagents.learn_02.tool.ToolExecutor;
import org.junit.jupiter.api.Test;

import java.util.function.Function;

/***
 * @author
 * createTime 2026-04-25  14:04
 * description
 */
public class Learn02Test {



    private void initConfig() {
        // 设置 SERPAPI_API_KEY , searchApi 是一个网页搜索工具，注册地址 https://serpapi.com/
        System.setProperty("SERPAPI_API_KEY", "你的key");

        // 设置大模型相关配置,这里使用 deepseek 也可以更换其他模型,地址:https://platform.deepseek.com/
        System.setProperty("LLM_BASE_URL", "https://api.deepseek.com/v1");
        System.setProperty("LLM_MODEL", "deepseek-chat");
        System.setProperty("LLM_API_KEY", "你的key");
    }

    /**
     * 测试 Search 工具
     */
    @Test
    public void searchTest() {
        initConfig();

        // 1.初始化工具执行器
        ToolExecutor toolExecutor = new ToolExecutor();
        // 2.注册我们的实战搜索工具
        toolExecutor.registerTool("Search",
                "一个网页搜索引擎。当你需要回答关于时事、事实以及在你的知识库中找不到的信息时，应使用此工具。",
                (query) -> SearchTool.search(query));
        // 3.打印可用的工具
        System.out.println("--- 可用的工具 ---");
        System.out.println(toolExecutor.getAvailableTools());
        // 3.智能体的Action调用，这次我们问一个实时性的问题
        System.out.println("--- 执行 Action: Search['英伟达最新的GPU型号是什么'] ---");

        String toolName = "Search";
        String toolInput = "英伟达最新的GPU型号是什么";
        Function<String, String> toolFunction = toolExecutor.getTool(toolName);

        if (toolFunction != null) {
            String observation = toolFunction.apply(toolInput);
            System.out.println("--- 观察 (Observation) ---");
            System.out.println(observation);
        } else {
            System.out.println(String.format("错误:未找到名为 '%s' 的工具", toolName));
        }
    }


    @Test
    public void exec() {
        initConfig();

        // 1.初始化工具执行器
        ToolExecutor toolExecutor = new ToolExecutor();
        // 2.注册我们的实战搜索工具
        toolExecutor.registerTool("Search",
                "一个网页搜索引擎。当你需要回答关于时事、事实以及在你的知识库中找不到的信息时，应使用此工具。",
                (query) -> SearchTool.search(query));

        String baseUrl = System.getProperty("LLM_BASE_URL");
        String model = System.getProperty("LLM_MODEL");
        String apiKey = System.getProperty("LLM_API_KEY");

        // 3.初始化LLM请求工具
        HelloAgentsLLM llmClient = new HelloAgentsLLM(baseUrl, model, apiKey);
        // 4. 初始化 智能体
        ReActAgent reActAgent = new ReActAgent(llmClient, toolExecutor,5);
        // 5.询问
        String  result =  reActAgent.run("华为最新手机型号及主要卖点");
        System.out.println("result:"+ result);
    }


}
