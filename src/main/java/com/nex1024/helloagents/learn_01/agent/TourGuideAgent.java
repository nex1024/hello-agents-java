package com.nex1024.helloagents.learn_01.agent;

import com.nex1024.helloagents.learn_01.component.OpenAICompatibleClient;
import com.nex1024.helloagents.learn_01.tool.GetWeatherTool;
import com.nex1024.helloagents.learn_01.tool.SearchAttractionsTool;
import com.nex1024.helloagents.learn_01.tool.Tool;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/***
 * @author ZhuLiZhong
 * createTime 2026-04-25  09:43
 * description
 */
public class TourGuideAgent {

    /**
     * 系统提示词
     */
    private static final String AGENT_SYSTEM_PROMPT = """
            你是一个智能旅行助手。你的任务是分析用户的请求，并使用可用工具一步步地解决问题。
            
            # 可用工具:
            - `getWeather(cityName)`: 查询指定城市的实时天气。参数：cityName - 城市名称
            - `getAttraction(cityName, weather)`: 根据城市和天气搜索推荐的旅游景点。参数：cityName - 城市名称，weather - 天气状况
            
            # 输出格式要求:
            你的每次回复必须严格遵循以下格式，包含一对Thought和Action：
            
            Thought: [你的思考过程和下一步计划]
            Action: [你要执行的具体行动]
            
            Action的格式必须是以下之一：
            1. 调用工具：工具名(参数名="参数值")
            2. 结束任务：Finish[最终答案]
            
            # 重要提示:
            - 每次只输出一对 Thought-Action
            - Action 必须在同一行，不要换行
            - 当收集到足够信息可以回答用户问题时，必须使用 Action: Finish[最终答案] 格式结束
            
            请开始吧！
            """;
    /**
     * 可用工具
     */
    private static final Map<String, Tool> AVAILABLE_TOOLS = Map.of("getWeather", new GetWeatherTool(),
            "getAttraction", new SearchAttractionsTool());


    public static void exec(String cityName) {
        // 1. 配置LLM客户端
        String baseUrl = System.getProperty("LLM_BASE_URL");
        String model = System.getProperty("LLM_MODEL");
        String apiKey = System.getProperty("LLM_API_KEY");

        OpenAICompatibleClient llm = new OpenAICompatibleClient(
                baseUrl, model, apiKey
        );

        // 2.初始化
        String userPrompt = String.format("你好，请帮我查询一下今天的%s天气，然后根据天气推荐一个合适的旅游景点。", cityName);
        List<String> promptHistory = new ArrayList<>();
        promptHistory.add("用户请求: " + userPrompt);

        System.out.println("用户输入: " + userPrompt);
        System.out.println("========================================");

        for (int i = 0; i < 5; i++) {
            System.out.println("--- 循环 " + (i + 1) + " ---\n");
            // 3.1. 构建Prompt
            String fullPrompt = String.join("\n", promptHistory);
            // 3.2. 调用LLM进行思考
            String llmOutput = llm.generate(fullPrompt, AGENT_SYSTEM_PROMPT);
            // 截断多余的Thought-Action对
            Pattern pattern = Pattern.compile(
                    "(Thought:.*?Action:.*?)(?=\\n\\s*(?:Thought:|Action:|Observation:)|\\Z)",
                    Pattern.DOTALL
            );
            Matcher matcher = pattern.matcher(llmOutput);
            if (matcher.find()) {
                String truncated = matcher.group(1).trim();
                if (!truncated.equals(llmOutput.trim())) {
                    llmOutput = truncated;
                    System.out.println("已截断多余的 Thought-Action 对");
                }
            }

            System.out.println("模型输出:\n" + llmOutput + "\n");
            promptHistory.add(llmOutput);

            // 3.3. 解析并执行行动
            Pattern actionPattern = Pattern.compile("Action: (.*)", Pattern.DOTALL);
            Matcher actionMatcher = actionPattern.matcher(llmOutput);

            if (!actionMatcher.find()) {
                String observation = "错误: 未能解析到 Action 字段。请确保你的回复严格遵循 'Thought: ... Action: ...' 的格式。";
                String observationStr = "Observation: " + observation;
                System.out.println(observationStr + "\n" + "========================================");
                promptHistory.add(observationStr);
                continue;
            }

            String actionStr = actionMatcher.group(1).trim();

            // 检查是否完成
            if (actionStr.startsWith("Finish")) {
                Pattern finishPattern = Pattern.compile("Finish\\[(.*)\\]");
                Matcher finishMatcher = finishPattern.matcher(actionStr);
                if (finishMatcher.find()) {
                    String finalAnswer = finishMatcher.group(1);
                    System.out.println("任务完成，最终答案: " + finalAnswer);
                    break;
                }
            }

            // 解析工具名和参数
            Pattern toolPattern = Pattern.compile("(\\w+)\\(");
            Matcher toolMatcher = toolPattern.matcher(actionStr);
            if (!toolMatcher.find()) {
                String observation = "错误: 无法解析工具名";
                String observationStr = "Observation: " + observation;
                System.out.println(observationStr + "\n" + "========================================");
                promptHistory.add(observationStr);
                continue;
            }

            String toolName = toolMatcher.group(1);

            // 提取参数
            Pattern argsPattern = Pattern.compile("(\\w+)=\"([^\"]*)\"");
            Matcher argsMatcher = argsPattern.matcher(actionStr);
            Map<String, String> kwargs = new HashMap<>();
            while (argsMatcher.find()) {
                kwargs.put(argsMatcher.group(1), argsMatcher.group(2));
            }

            // 执行工具
            String observation;
            if (AVAILABLE_TOOLS.containsKey(toolName)) {
                observation = AVAILABLE_TOOLS.get(toolName).execute(kwargs);
            } else {
                observation = "错误:未定义的工具 '" + toolName + "'";
            }

            // 3.4. 记录观察结果
            String observationStr = "Observation: " + observation;
            System.out.println(observationStr + "\n" + "========================================");
            promptHistory.add(observationStr);
        }
    }


}
