package com.example.demo.shared.domain;

public enum WikiArticleType {
    RUNBOOK("Runbook", "runbook", "book"),
    POSTMORTEM("Post-mortem", "postmortem", "shield");

    private final String label;
    private final String key;
    private final String icon;

    WikiArticleType(String label, String key, String icon) {
        this.label = label;
        this.key = key;
        this.icon = icon;
    }

    public String getLabel() {
        return label;
    }

    public String getKey() {
        return key;
    }

    public String getIcon() {
        return icon;
    }
}
