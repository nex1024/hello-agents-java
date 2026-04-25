package com.nex1024.helloagents.learn_02.tool;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/***
 * @author
 * createTime 2026-04-25  14:17
 * description
 */
public class ToolExecutor {

    // 工具信息内部类
    private static class ToolInfo {
        String description;
        Function<String, String> func;  // 输入String，输出String的函数

        ToolInfo(String description, Function<String, String> func) {
            this.description = description;
            this.func = func;
        }
    }

    private final Map<String, ToolInfo> tools;

    public ToolExecutor() {
        this.tools = new HashMap<>();
    }

    /**
     * 向工具箱中注册一个新工具
     *
     * @param name 工具名称
     * @param description 工具描述
     * @param func 工具执行函数
     */
    public void registerTool(String name, String description, Function<String, String> func) {
        if (tools.containsKey(name)) {
            System.out.println("警告: 工具 '" + name + "' 已存在，将被覆盖。");
        }
        tools.put(name, new ToolInfo(description, func));
        System.out.println("工具 '" + name + "' 已注册。");
    }

    /**
     * 根据名称获取一个工具的执行函数
     *
     * @param name 工具名称
     * @return 工具执行函数，如果不存在则返回null
     */
    public Function<String, String> getTool(String name) {
        ToolInfo info = tools.get(name);
        return info != null ? info.func : null;
    }

    /**
     * 获取所有可用工具的格式化描述字符串
     *
     * @return 工具描述字符串
     */
    public String getAvailableTools() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, ToolInfo> entry : tools.entrySet()) {
            sb.append("- ").append(entry.getKey())
                    .append(": ").append(entry.getValue().description)
                    .append("\n");
        }
        // 移除最后一个换行符
        if (!sb.isEmpty()) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    /**
     * 执行指定的工具
     *
     * @param name 工具名称
     * @param input 工具输入参数
     * @return 工具执行结果，如果工具不存在则返回错误信息
     */
    public String executeTool(String name, String input) {
        Function<String, String> tool = getTool(name);
        if (tool == null) {
            return "错误: 工具 '" + name + "' 不存在。可用工具:\n" + getAvailableTools();
        }
        try {
            return tool.apply(input);
        } catch (Exception e) {
            return "执行工具 '" + name + "' 时发生错误: " + e.getMessage();
        }
    }

}
