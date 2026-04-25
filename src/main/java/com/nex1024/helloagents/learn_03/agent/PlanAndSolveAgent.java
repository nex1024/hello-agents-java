package com.nex1024.helloagents.learn_03.agent;

import com.nex1024.helloagents.learn_03.component.Executor;
import com.nex1024.helloagents.learn_03.component.HelloAgentsLLM;
import com.nex1024.helloagents.learn_03.component.Planner;

import java.util.List;

/***
 * @author
 * createTime 2026-04-25  17:57
 * description
 */
public class PlanAndSolveAgent {

    private final HelloAgentsLLM llmClient;
    private final Planner planner;
    private final Executor executor;

    public PlanAndSolveAgent(HelloAgentsLLM llmClient) {
        this.llmClient = llmClient;
        this.planner = new Planner(this.llmClient);
        this.executor = new Executor(this.llmClient);
    }

    public void run(String question) {
        System.out.println("\n--- 开始处理问题 ---\n问题: " + question);
        List<String> plan = planner.plan(question);
        if (plan == null || plan.isEmpty()) {
            System.out.println("\n--- 任务终止 --- \n无法生成有效的行动计划。");
            return;
        }
        String finalAnswer = executor.execute(question, plan);
        System.out.println("\n--- 任务完成 ---\n最终答案: " + finalAnswer);
    }
}
