package com.nex1024.helloagents.demo;

import com.nex1024.helloagents.learn_01.agent.TourGuideAgent;
import org.junit.jupiter.api.Test;


/***
 * @author
 * createTime 2026-04-24  17:33
 * description
 *
 */
public class Learn01Test {


    /**
     * 1.通过系统提示词告诉大模型有 “获取天气” 和 “景点推荐” 工具
     * 2.让大模型返回固定格式结构
     *       Thought: [你的思考过程和下一步计划]
     *       Action: [你要执行的具体行动]
     * 3.根据返回的 Action 判断是调用工具（Action: 工具名(参数名="参数值")）还是完成回答 (Action: Finish)
     *
     */
    @Test
    public void exec() {
        // 初始化环境变量
        initConfig();
        // 调用 Agent
        TourGuideAgent.exec("杭州");
    }

    private void initConfig() {
        // 设置 TAVILY_API_KEY , Tavily 是一个为 AI 应用打造的搜索引擎， 提供了免费套餐（每月1000次查询），注册地址 https://www.tavily.com/
        System.setProperty("TAVILY_API_KEY", "更换你自己的");
        // 设置大模型相关配置,这里使用 deepseek 也可以更换其他模型,地址:https://platform.deepseek.com/
        System.setProperty("LLM_BASE_URL", "https://api.deepseek.com/v1");
        System.setProperty("LLM_MODEL", "deepseek-chat");
        System.setProperty("LLM_API_KEY", "更换你自己的");
    }




}
