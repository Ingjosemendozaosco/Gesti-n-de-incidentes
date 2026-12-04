package com.example.demo.dashboard.dto;

public class FeaturedDevView {

    private Long id;
    private String name;
    private String displayName;
    private String initials;
    private String color;
    private String specialtyLabel;
    private int resolved;
    private long activeTickets;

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

    public int getResolved() {
        return resolved;
    }

    public void setResolved(int resolved) {
        this.resolved = resolved;
    }

    public long getActiveTickets() {
        return activeTickets;
    }

    public void setActiveTickets(long activeTickets) {
        this.activeTickets = activeTickets;
    }
}
