package com.example.demo.dashboard.dto;

public class DailyBarView {

    private String label;
    private long value;
    private int percent;
    private boolean peak;
    private boolean today;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public long getValue() {
        return value;
    }

    public void setValue(long value) {
        this.value = value;
    }

    public int getPercent() {
        return percent;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }

    public boolean isPeak() {
        return peak;
    }

    public void setPeak(boolean peak) {
        this.peak = peak;
    }

    public boolean isToday() {
        return today;
    }

    public void setToday(boolean today) {
        this.today = today;
    }
}
