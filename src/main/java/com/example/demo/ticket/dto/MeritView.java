package com.example.demo.ticket.dto;

/** Ticket resuelto que se muestra como mérito en el perfil de un desarrollador. */
public class MeritView {

    private Long id;
    private String code;
    private String title;
    private String projectName;
    private String priorityLabel;
    private String priorityKey;
    private String resolvedLabel;
    private String timeLabel;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getPriorityLabel() {
        return priorityLabel;
    }

    public void setPriorityLabel(String priorityLabel) {
        this.priorityLabel = priorityLabel;
    }

    public String getPriorityKey() {
        return priorityKey;
    }

    public void setPriorityKey(String priorityKey) {
        this.priorityKey = priorityKey;
    }

    public String getResolvedLabel() {
        return resolvedLabel;
    }

    public void setResolvedLabel(String resolvedLabel) {
        this.resolvedLabel = resolvedLabel;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public void setTimeLabel(String timeLabel) {
        this.timeLabel = timeLabel;
    }
}
