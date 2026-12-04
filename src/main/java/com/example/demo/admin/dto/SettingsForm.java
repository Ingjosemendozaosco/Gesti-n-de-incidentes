package com.example.demo.admin.dto;

public class SettingsForm {

    private int slaLow = 72;
    private int slaMedium = 48;
    private int slaHigh = 24;
    private int slaCritical = 4;
    private String autoAssignMode = "SPECIALTY";
    private int wipLimit = 4;
    private String sprintName = "Sprint 24 · Estabilidad";
    private String teamName = "Equipo de Desarrollo";

    public int getSlaLow() {
        return slaLow;
    }

    public void setSlaLow(int slaLow) {
        this.slaLow = slaLow;
    }

    public int getSlaMedium() {
        return slaMedium;
    }

    public void setSlaMedium(int slaMedium) {
        this.slaMedium = slaMedium;
    }

    public int getSlaHigh() {
        return slaHigh;
    }

    public void setSlaHigh(int slaHigh) {
        this.slaHigh = slaHigh;
    }

    public int getSlaCritical() {
        return slaCritical;
    }

    public void setSlaCritical(int slaCritical) {
        this.slaCritical = slaCritical;
    }

    public String getAutoAssignMode() {
        return autoAssignMode;
    }

    public void setAutoAssignMode(String autoAssignMode) {
        this.autoAssignMode = autoAssignMode;
    }

    public int getWipLimit() {
        return wipLimit;
    }

    public void setWipLimit(int wipLimit) {
        this.wipLimit = wipLimit;
    }

    public String getSprintName() {
        return sprintName;
    }

    public void setSprintName(String sprintName) {
        this.sprintName = sprintName;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }
}
