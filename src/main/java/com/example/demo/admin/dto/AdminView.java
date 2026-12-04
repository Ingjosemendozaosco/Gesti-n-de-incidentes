package com.example.demo.admin.dto;

import com.example.demo.project.dto.ProjectView;
import com.example.demo.team.dto.UserView;

import java.util.ArrayList;
import java.util.List;

public class AdminView {

    private String mttrLabel;
    private long avgMinutes;
    private int closureRate;
    private int slaCompliance;
    private long totalTickets;
    private long resolvedTickets;
    private long openTickets;
    private long createdToday;
    private long createdWeek;
    private long criticalOpen;
    private long unassignedOpen;
    private List<DevMetricView> devMetrics = new ArrayList<>();
    private List<ProjectMetricView> projectMetrics = new ArrayList<>();
    private List<StatusMetricView> statusMetrics = new ArrayList<>();
    private List<UserView> team = new ArrayList<>();
    private List<ProjectView> projects = new ArrayList<>();
    private SettingsForm settings = new SettingsForm();
    private int totalViews;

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

    public int getClosureRate() {
        return closureRate;
    }

    public void setClosureRate(int closureRate) {
        this.closureRate = closureRate;
    }

    public int getSlaCompliance() {
        return slaCompliance;
    }

    public void setSlaCompliance(int slaCompliance) {
        this.slaCompliance = slaCompliance;
    }

    public long getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(long totalTickets) {
        this.totalTickets = totalTickets;
    }

    public long getResolvedTickets() {
        return resolvedTickets;
    }

    public void setResolvedTickets(long resolvedTickets) {
        this.resolvedTickets = resolvedTickets;
    }

    public long getOpenTickets() {
        return openTickets;
    }

    public void setOpenTickets(long openTickets) {
        this.openTickets = openTickets;
    }

    public long getCreatedToday() {
        return createdToday;
    }

    public void setCreatedToday(long createdToday) {
        this.createdToday = createdToday;
    }

    public long getCreatedWeek() {
        return createdWeek;
    }

    public void setCreatedWeek(long createdWeek) {
        this.createdWeek = createdWeek;
    }

    public long getCriticalOpen() {
        return criticalOpen;
    }

    public void setCriticalOpen(long criticalOpen) {
        this.criticalOpen = criticalOpen;
    }

    public long getUnassignedOpen() {
        return unassignedOpen;
    }

    public void setUnassignedOpen(long unassignedOpen) {
        this.unassignedOpen = unassignedOpen;
    }

    public List<DevMetricView> getDevMetrics() {
        return devMetrics;
    }

    public void setDevMetrics(List<DevMetricView> devMetrics) {
        this.devMetrics = devMetrics;
    }

    public List<ProjectMetricView> getProjectMetrics() {
        return projectMetrics;
    }

    public void setProjectMetrics(List<ProjectMetricView> projectMetrics) {
        this.projectMetrics = projectMetrics;
    }

    public List<StatusMetricView> getStatusMetrics() {
        return statusMetrics;
    }

    public void setStatusMetrics(List<StatusMetricView> statusMetrics) {
        this.statusMetrics = statusMetrics;
    }

    public List<UserView> getTeam() {
        return team;
    }

    public void setTeam(List<UserView> team) {
        this.team = team;
    }

    public List<ProjectView> getProjects() {
        return projects;
    }

    public void setProjects(List<ProjectView> projects) {
        this.projects = projects;
    }

    public SettingsForm getSettings() {
        return settings;
    }

    public void setSettings(SettingsForm settings) {
        this.settings = settings;
    }

    public int getTotalViews() {
        return totalViews;
    }

    public void setTotalViews(int totalViews) {
        this.totalViews = totalViews;
    }
}
