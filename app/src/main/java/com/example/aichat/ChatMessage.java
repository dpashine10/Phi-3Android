package com.example.aichat;

public class ChatMessage {
    public static final int USER = 0;
    public static final int BOT = 1;

    private final int role;
    private String text;

    public ChatMessage(int role, String text) {
        this.role = role;
        this.text = text;
    }

    public int getRole() { return role; }
    public String getText() { return text; }
    public void appendText(String more) { this.text += more; }
    public void setText(String t) { this.text = t; }
}
