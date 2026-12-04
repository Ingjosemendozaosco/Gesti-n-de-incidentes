package com.example.demo.admin.dto;

public class DevMetricView {

    private Long id;
    private String name;
    private String displayName;
    private String initials;
    private String color;
    private String specialtyLabel;
    private String roleLabel;
    private long resolved;
    private long active;
    private long review;
    private String mttrLabel;
    private long avgMinutes;
    private int slaCompliance;
    private int workloadPercent;
    private int weeklyResolved;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getInitials() {
        return initials;
    }

    public void setInitials(String initials) {
        this.initials = initials;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSpecialtyLabel() {
        return specialtyLabel;
    }

    public void setSpecialtyLabel(String specialtyLabel) {
        this.specialtyLabel = specialtyLabel;
    }

    public String getRoleLabel() {
        return roleLabel;
    }

    public void setRoleLabel(String roleLabel) {
        this.roleLabel = roleLabel;
    }

    public long getResolved() {
        return resolved;
    }

    public void setResolved(long resolved) {
        this.resolved = resolved;
    }

    public long getActive() {
        return active;
    }

    public void setActive(long active) {
        this.active = active;
    }

    public long getReview() {
        return review;
    }

    public void setReview(long review) {
        this.review = review;
    }

    public String getMttrLabel() {
        return mttrLabel;
    }

    public void setMttrLabel(String mttrLabel) {
        this.mttrLabel = mttrLabel;
    }

    public long getAvgMinutes() {
        return avgMinutes;
    }

    public void setAvgMinutes(long avgMinutes) {
        this.avgMinutes = avgMinutes;
    }

    public int getSlaCompliance() {
        return slaCompliance;
    }

    public void setSlaCompliance(int slaCompliance) {
        this.slaCompliance = slaCompliance;
    }

    public int getWorkloadPercent() {
        return workloadPercent;
    }

    public void setWorkloadPercent(int workloadPercent) {
        this.workloadPercent = workloadPercent;
    }

    public int getWeeklyResolved() {
        return weeklyResolved;
    }

    public void setWeeklyResolved(int weeklyResolved) {
        this.weeklyResolved = weeklyResolved;
    }
}
