package com.example.demo.shared.domain;

public enum Specialty {
    FRONTEND("Frontend", "frontend", "layout"),
    BACKEND("Backend", "backend", "server"),
    DEVOPS("DevOps", "devops", "cloud"),
    FULLSTACK("Fullstack", "fullstack", "layers");

    private final String label;
    private final String key;
    private final String icon;

    Specialty(String label, String key, String icon) {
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
