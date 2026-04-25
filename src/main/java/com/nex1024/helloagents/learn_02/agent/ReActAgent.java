package com.nex1024.helloagents.learn_02.agent;

import com.nex1024.helloagents.learn_02.component.HelloAgentsLLM;
import com.nex1024.helloagents.learn_02.tool.ToolExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/***
 * @author
 * createTime 2026-04-25  14:30
 * description
 */
@Slf4j
public class ReActAgent {

    private static final String REACT_PROMPT_TEMPLATE = """
            请注意，你是一个有能力调用外部工具的智能助手。
            
            可用工具如下:
            {{tools}}
            
            请严格按照以下格式进行回应:
            
            Thought: 你的思考过程，用于分析问题、拆解任务和规划下一步行动。
            Action: 你决定采取的行动，必须是以下格式之一:
            - `{{toolName}}[{{toolInput}}]`:调用一个可用工具。
            - `Finish[最终答案]`:当你认为已经获得最终答案时。
            - 当你收集到足够的信息，能够回答用户的最终问题时，你必须在Action:字段后使用 Finish[最终答案] 来输出最终答案。
            
            ## 重要提醒
            1. 每次回应必须包含Thought、Action、Action Input三部分（每次只返回1个工具）
            2. 工具调用的格式必须严格遵循
            3. 只有当你确信有足够信息回答问题时，才使用Finish
            4. 如果工具返回的信息不够，继续使用其他工具或相同工具的不同参数
            5. 请务必在达到最大步骤 maxSteps 前完成任务
            
            ## 步骤进度
            最大步骤: {{maxSteps}}
            当前步骤: {{currentStep}}
            
            现在，请开始解决以下问题:
            Question: {{question}}
            History: {{history}}
            
            """;


    /**
     * 请求 llm 客户端
     */
    private final HelloAgentsLLM llmClient;
    /**
     * 工具列表
     */
    private final ToolExecutor toolExecutor;
    /**
     * 最大循环次数
     */
    private final int maxSteps;
    /**
     * 历史对话
     */
    private List<String> history;


    public ReActAgent(HelloAgentsLLM llmClient, ToolExecutor toolExecutor, int maxSteps) {
        this.llmClient = llmClient;
        this.toolExecutor = toolExecutor;
        this.maxSteps = maxSteps;
        this.history = new ArrayList<>();
    }

    public ReActAgent(HelloAgentsLLM llmClient, ToolExecutor toolExecutor) {
        this(llmClient, toolExecutor, 5); // 默认最大步数为5
    }


    public String run(String question) {
        // 每次运行需要清空历史对话
        history = new ArrayList<>();
        int currentStep = 0;

        while (currentStep < maxSteps) {
            currentStep++;
            log.info("--- 第: {}  步 ---", currentStep);
            String toolsDesc = toolExecutor.getAvailableTools();
            String historyStr = String.join("\n", history);
            String prompt = REACT_PROMPT_TEMPLATE
                    .replace("{{tools}}", toolsDesc)
                    .replace("{{question}}", question)
                    .replace("{{history}}", historyStr)
                    .replace("{{maxSteps}}", "" + maxSteps)
                    .replace("{{currentStep}}", "" + currentStep);

            String response = llmClient.invoke(prompt);
            log.info("response:{}", response);
            if (!StringUtils.hasText(response)) {
                log.error("错误：LLM未能返回有效响应。");
                break;
            }
            String[] parseOutputResult = parseOutput(response);
            String thought = parseOutputResult[0];
            String action = parseOutputResult[1];

            if (!StringUtils.hasText(thought)) {
                log.error("思考: {}", thought);
                break;
            }

            if (!StringUtils.hasText(action)) {
                log.error("警告：未能解析出有效的Action，流程终止。");
                break;
            }

            // 如果是Finish指令，提取最终答案并结束
            if (action.contains("Finish")) {
                return parseActionInput(action);
            }

            String[] parseActionResult = parseAction(action);
            String toolName = parseActionResult[0];
            String toolInput = parseActionResult[1];
            if (!StringUtils.hasText(toolName) || !StringUtils.hasText(toolInput)) {
                history.add("Observation: 无效的Action格式，请检查。");
                continue;
            }
            log.info("行动:{} {}", toolName, toolInput);

            Function<String, String> tool = toolExecutor.getTool(toolName);
            if (tool == null) {
                return String.format("未找到名为 '%s' 的工具", toolName);
            }
            String observation = tool.apply(toolInput);
            log.info("观察:{}", observation);
            history.add("Action:" + action);
            history.add("Observation:" + observation);
        }
        log.info("已达到最大步数，流程终止。");
        return "";
    }


    public String[] parseOutput(String response) {
        // 匹配 Thought: 后面直到 \nAction: 或文本末尾的内容
        Pattern thoughtPattern = Pattern.compile("Thought[：:]\\s*(.*?)(?=\\nAction:|$)", Pattern.DOTALL);
        // 匹配 Action: 后面直到文本末尾的内容
        Pattern actionPattern = Pattern.compile("Action[：:]\\s*(.*?)$", Pattern.DOTALL);

        Matcher thoughtMatcher = thoughtPattern.matcher(response);
        Matcher actionMatcher = actionPattern.matcher(response);

        String thought = null;
        String action = null;

        if (thoughtMatcher.find()) {
            thought = thoughtMatcher.group(1).trim();
        }
        if (actionMatcher.find()) {
            action = actionMatcher.group(1).trim();
        }

        return new String[]{thought, action};
    }


    public String parseActionInput(String actionText) {
        // 匹配: 一个或多个字母/数字/下划线 + 方括号内任意字符（包括换行）
        Pattern pattern = Pattern.compile("\\w+\\[(.*)\\]", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(actionText);

        if (matcher.find()) {  // 使用 find() 而非 matches() 以获得更灵活的行为
            return matcher.group(1);
        }
        return "";
    }


    public String[] parseAction(String actionText) {
        // 匹配: 动作名称(字母/数字/下划线) + 方括号 + 参数内容(任意字符) + 结束方括号
        Pattern pattern = Pattern.compile("(\\w+)\\[(.*)\\]", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(actionText);

        if (matcher.find()) {
            String actionName = matcher.group(1);
            String actionInput = matcher.group(2);
            return new String[]{actionName, actionInput};
        }
        return new String[]{null, null};
    }


}
