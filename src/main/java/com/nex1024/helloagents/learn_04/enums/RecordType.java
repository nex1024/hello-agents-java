package com.nex1024.helloagents.learn_04.enums;

/***
 * @author
 * createTime 2026-04-25  18:44
 * description  记录类型
 */
public enum RecordType {

    EXECUTION("execution"),
    REFLECTION("reflection");

    private final String value;

    RecordType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static RecordType fromValue(String value) {
        for (RecordType type : RecordType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown record type: " + value);
    }
}
