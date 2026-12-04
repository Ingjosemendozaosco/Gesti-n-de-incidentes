package com.example.demo.notification.dto;

public class NotificationView {

    private Long id;
    private String message;
    private String link;
    private boolean read;
    private String typeLabel;
    private String typeKey;
    private String typeIcon;
    private String actorName;
    private String actorInitials;
    private String actorColor;
    private String createdAtLabel;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public String getTypeLabel() {
        return typeLabel;
    }

    public void setTypeLabel(String typeLabel) {
        this.typeLabel = typeLabel;
    }

    public String getTypeKey() {
        return typeKey;
    }

    public void setTypeKey(String typeKey) {
        this.typeKey = typeKey;
    }

    public String getTypeIcon() {
        return typeIcon;
    }

    public void setTypeIcon(String typeIcon) {
        this.typeIcon = typeIcon;
    }

    public String getActorName() {
        return actorName;
    }

    public void setActorName(String actorName) {
        this.actorName = actorName;
    }

    public String getActorInitials() {
        return actorInitials;
    }

    public void setActorInitials(String actorInitials) {
        this.actorInitials = actorInitials;
    }

    public String getActorColor() {
        return actorColor;
    }

    public void setActorColor(String actorColor) {
        this.actorColor = actorColor;
    }

    public String getCreatedAtLabel() {
        return createdAtLabel;
    }

    public void setCreatedAtLabel(String createdAtLabel) {
        this.createdAtLabel = createdAtLabel;
    }
}
