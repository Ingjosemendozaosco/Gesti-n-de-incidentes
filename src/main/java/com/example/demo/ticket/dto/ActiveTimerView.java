package com.example.demo.ticket.dto;

/**
 * Cronómetro activo del usuario actual, usado por el mini-reproductor global.
 */
public class ActiveTimerView {

    private Long id;
    private String code;
    private String title;
    private String projectName;
    private long startMillis;
    private int spentMinutes;
    private int spentSeconds;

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

    public long getStartMillis() {
        return startMillis;
    }

    public void setStartMillis(long startMillis) {
        this.startMillis = startMillis;
    }

    public int getSpentMinutes() {
        return spentMinutes;
    }

    public void setSpentMinutes(int spentMinutes) {
        this.spentMinutes = spentMinutes;
    }

    public int getSpentSeconds() {
        return spentSeconds;
    }

    public void setSpentSeconds(int spentSeconds) {
        this.spentSeconds = spentSeconds;
    }
}
