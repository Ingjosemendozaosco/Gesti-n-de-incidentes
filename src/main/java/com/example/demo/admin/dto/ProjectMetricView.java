package com.example.demo.admin.dto;

public class ProjectMetricView {

    private Long id;
    private String name;
    private String color;
    private long total;
    private long open;
    private long resolved;
    private long critical;
    private String mttrLabel;
    private long avgMinutes;
    private int resolvedPercent;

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

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getOpen() {
        return open;
    }

    public void setOpen(long open) {
        this.open = open;
    }

    public long getResolved() {
        return resolved;
    }

    public void setResolved(long resolved) {
        this.resolved = resolved;
    }

    public long getCritical() {
        return critical;
    }

    public void setCritical(long critical) {
        this.critical = critical;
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

    public int getResolvedPercent() {
        return resolvedPercent;
    }

    public void setResolvedPercent(int resolvedPercent) {
        this.resolvedPercent = resolvedPercent;
    }
}
