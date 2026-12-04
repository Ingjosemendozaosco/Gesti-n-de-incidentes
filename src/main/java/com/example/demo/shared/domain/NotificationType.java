package com.example.demo.shared.domain;

public enum NotificationType {
    MENTION("Mención", "mention", "at"),
    ASSIGNMENT("Asignación", "assignment", "user-check"),
    STATUS("Cambio de estado", "status", "refresh"),
    SLA("Alerta de SLA", "sla", "clock"),
    COMMENT("Comentario", "comment", "message");

    private final String label;
    private final String key;
    private final String icon;

    NotificationType(String label, String key, String icon) {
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
