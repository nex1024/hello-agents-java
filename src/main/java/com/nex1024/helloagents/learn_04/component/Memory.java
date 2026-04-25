package com.nex1024.helloagents.learn_04.component;

import com.nex1024.helloagents.learn_04.dto.MemoryRecord;
import com.nex1024.helloagents.learn_04.enums.RecordType;

import java.util.ArrayList;
import java.util.List;

/***
 * @author ZhuLiZhong
 * createTime 2026-04-25  18:42
 * description 一个简单的短期记忆模块，用于存储智能体的行动与反思轨迹。
 */
public class Memory {


    // 初始化一个空列表来存储所有记录
    private final List<MemoryRecord> records;

    /**
     * 构造函数 - 初始化短期记忆模块
     */
    public Memory() {
        this.records = new ArrayList<>();
    }

    /**
     * 向记忆中添加一条新记录
     *
     * @param recordType 记录的类型 ('execution' 或 'reflection')
     * @param content    记录的具体内容 (例如，生成的代码或反思的反馈)
     */
    public void addRecord(RecordType recordType, String content) {
        MemoryRecord record = new MemoryRecord(recordType, content);
        records.add(record);
        System.out.println("📝 记忆已更新，新增一条 '" + recordType.getValue() + "' 记录。");
    }

    /**
     * 向记忆中添加一条新记录（使用字符串类型参数，兼容原Python接口）
     *
     * @param recordType 记录的类型 ('execution' 或 'reflection')
     * @param content    记录的具体内容
     */
    public void addRecord(String recordType, String content) {
        addRecord(RecordType.fromValue(recordType), content);
    }

    /**
     * 将所有记忆记录格式化为一个连贯的字符串文本，用于构建提示词
     *
     * @return 格式化后的轨迹字符串
     */
    public String getTrajectory() {
        StringBuilder trajectory = new StringBuilder();
        for (MemoryRecord record : records) {
            if (record.getType() == RecordType.EXECUTION) {
                trajectory.append("--- 上一轮尝试 (代码) ---\n")
                        .append(record.getContent())
                        .append("\n\n");
            } else if (record.getType() == RecordType.REFLECTION) {
                trajectory.append("--- 评审员反馈 ---\n")
                        .append(record.getContent())
                        .append("\n\n");
            }
        }
        return trajectory.toString().trim();
    }

    /**
     * 获取最近一次的执行结果 (例如，最新生成的代码)
     *
     * @return 最近一次执行的内容，如果没有找到则返回null
     */
    public String getLastExecution() {
        for (int i = records.size() - 1; i >= 0; i--) {
            MemoryRecord record = records.get(i);
            if (record.getType() == RecordType.EXECUTION) {
                return record.getContent();
            }
        }
        return null;
    }

    /**
     * 获取所有记录
     *
     * @return 记录列表
     */
    public List<MemoryRecord> getAllRecords() {
        return new ArrayList<>(records);
    }

    /**
     * 清空所有记忆记录
     */
    public void clear() {
        records.clear();
        System.out.println("🧹 记忆已清空。");
    }

    /**
     * 获取记忆中的记录数量
     *
     * @return 记录总数
     */
    public int getRecordCount() {
        return records.size();
    }

    /**
     * 检查记忆是否为空
     *
     * @return 如果为空返回 true
     */
    public boolean isEmpty() {
        return records.isEmpty();
    }
}
