package com.example.demo.shared.domain;

public enum TicketType {
    BUG("Bug", "bug", "bug"),
    PRODUCTION_INCIDENT("Incidente de Producción", "incident", "zap"),
    IMPROVEMENT("Mejora", "improvement", "sparkles"),
    TECH_TASK("Tarea Técnica", "task", "wrench");

    private final String label;
    private final String key;
    private final String icon;

    TicketType(String label, String key, String icon) {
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
