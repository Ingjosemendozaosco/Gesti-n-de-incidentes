package com.example.demo.shared.domain;

public enum TeamRole {
    ADMIN("Administrador", "admin"),
    DEVELOPER("Desarrollador", "developer"),
    QA("QA / Revisor", "qa");

    private final String label;
    private final String key;

    TeamRole(String label, String key) {
        this.label = label;
        this.key = key;
    }

    public String getLabel() {
        return label;
    }

    public String getKey() {
        return key;
    }
}
