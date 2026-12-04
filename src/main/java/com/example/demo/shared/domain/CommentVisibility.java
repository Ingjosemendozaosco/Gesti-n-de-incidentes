package com.example.demo.shared.domain;

public enum CommentVisibility {
    PUBLIC("Comentario público", "public"),
    INTERNAL("Nota técnica interna", "internal");

    private final String label;
    private final String key;

    CommentVisibility(String label, String key) {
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
