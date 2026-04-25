package com.nex1024.helloagents.learn_03.dto;

/***
 * @author
 * createTime 2026-04-25  18:07
 * description
 */
public class Message {

    private final String role;
    private final String content;

    public Message(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }
}
