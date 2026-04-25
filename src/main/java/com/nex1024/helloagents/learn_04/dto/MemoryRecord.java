package com.nex1024.helloagents.learn_04.dto;

import com.nex1024.helloagents.learn_04.enums.RecordType;

import java.util.HashMap;
import java.util.Map;

/***
 * @author
 * createTime 2026-04-25  18:45
 * description 记忆记录类
 */
public class MemoryRecord {

    private final RecordType type;
    private final String content;

    public MemoryRecord(RecordType type, String content) {
        this.type = type;
        this.content = content;
    }

    public RecordType getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<>();
        map.put("type", type.getValue());
        map.put("content", content);
        return map;
    }
}
