package com.example.demo.dashboard.dto;

public class WorkloadView {

    private Long id;
    private String name;
    private String displayName;
    private String initials;
    private String color;
    private String specialtyLabel;
    private String availabilityKey;
    private String availabilityLabel;
    private long activeTickets;
    private int capacityPercent;
    private boolean overLimit;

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

    public String getAvailabilityKey() {
        return availabilityKey;
    }

    public void setAvailabilityKey(String availabilityKey) {
        this.availabilityKey = availabilityKey;
    }

    public String getAvailabilityLabel() {
        return availabilityLabel;
    }

    public void setAvailabilityLabel(String availabilityLabel) {
        this.availabilityLabel = availabilityLabel;
    }

    public long getActiveTickets() {
        return activeTickets;
    }

    public void setActiveTickets(long activeTickets) {
        this.activeTickets = activeTickets;
    }

    public int getCapacityPercent() {
        return capacityPercent;
    }

    public void setCapacityPercent(int capacityPercent) {
        this.capacityPercent = capacityPercent;
    }

    public boolean isOverLimit() {
        return overLimit;
    }

    public void setOverLimit(boolean overLimit) {
        this.overLimit = overLimit;
    }
}
