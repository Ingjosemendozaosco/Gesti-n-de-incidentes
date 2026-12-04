package com.example.demo.ticket.dto;

public class CommentView {

    private Long id;
    private String authorName;
    private String authorInitials;
    private String authorColor;
    private String body;
    private boolean internal;
    private String visibilityLabel;
    private String createdAtLabel;
    private String authorRole;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorInitials() {
        return authorInitials;
    }

    public void setAuthorInitials(String authorInitials) {
        this.authorInitials = authorInitials;
    }

    public String getAuthorColor() {
        return authorColor;
    }

    public void setAuthorColor(String authorColor) {
        this.authorColor = authorColor;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public boolean isInternal() {
        return internal;
    }

    public void setInternal(boolean internal) {
        this.internal = internal;
    }

    public String getVisibilityLabel() {
        return visibilityLabel;
    }

    public void setVisibilityLabel(String visibilityLabel) {
        this.visibilityLabel = visibilityLabel;
    }

    public String getCreatedAtLabel() {
        return createdAtLabel;
    }

    public void setCreatedAtLabel(String createdAtLabel) {
        this.createdAtLabel = createdAtLabel;
    }

    public String getAuthorRole() {
        return authorRole;
    }

    public void setAuthorRole(String authorRole) {
        this.authorRole = authorRole;
    }
}
