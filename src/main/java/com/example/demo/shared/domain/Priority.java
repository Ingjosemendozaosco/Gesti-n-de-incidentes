package com.example.demo.shared.domain;

public enum Priority {
    LOW("Baja", "low", 72),
    MEDIUM("Media", "medium", 48),
    HIGH("Alta", "high", 24),
    CRITICAL("Crítica", "critical", 4);

    private final String label;
    private final String key;
    private final int defaultSlaHours;

    Priority(String label, String key, int defaultSlaHours) {
        this.label = label;
        this.key = key;
        this.defaultSlaHours = defaultSlaHours;
    }

    public String getLabel() {
        return label;
    }

    public String getKey() {
        return key;
    }

    public int getDefaultSlaHours() {
        return defaultSlaHours;
    }
}
