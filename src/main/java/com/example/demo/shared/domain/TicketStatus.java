package com.example.demo.shared.domain;

public enum TicketStatus {
    BACKLOG("Nuevo / Backlog", "Backlog", "backlog", 0),
    ANALYSIS("En Análisis", "En análisis", "analysis", 1),
    DEVELOPMENT("En Desarrollo / Fix", "En desarrollo", "development", 2),
    REVIEW("En Revisión (QA / Code Review)", "En revisión", "review", 3),
    RESOLVED("Resuelto", "Resuelto", "resolved", 4);

    private final String label;
    private final String shortLabel;
    private final String key;
    private final int order;

    TicketStatus(String label, String shortLabel, String key, int order) {
        this.label = label;
        this.shortLabel = shortLabel;
        this.key = key;
        this.order = order;
    }

    public String getLabel() {
        return label;
    }

    public String getShortLabel() {
        return shortLabel;
    }

    public String getKey() {
        return key;
    }

    public int getOrder() {
        return order;
    }

    public boolean isActive() {
        return this != RESOLVED;
    }
}
