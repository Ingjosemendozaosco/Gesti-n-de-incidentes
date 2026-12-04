package com.example.demo.dashboard.dto;

public class ExecutiveSummaryView {

    private String mttrLabel;
    private String mttrTrend;
    private String mttrTrendTone;
    private int closureRate;
    private String closureTrend;
    private String closureTrendTone;
    private long createdToday;
    private long resolvedWeek;
    private long totalResolved;
    private String avgLabel;

    public String getMttrLabel() {
        return mttrLabel;
    }

    public void setMttrLabel(String mttrLabel) {
        this.mttrLabel = mttrLabel;
    }

    public String getMttrTrend() {
        return mttrTrend;
    }

    public void setMttrTrend(String mttrTrend) {
        this.mttrTrend = mttrTrend;
    }

    public String getMttrTrendTone() {
        return mttrTrendTone;
    }

    public void setMttrTrendTone(String mttrTrendTone) {
        this.mttrTrendTone = mttrTrendTone;
    }

    public int getClosureRate() {
        return closureRate;
    }

    public void setClosureRate(int closureRate) {
        this.closureRate = closureRate;
    }

    public String getClosureTrend() {
        return closureTrend;
    }

    public void setClosureTrend(String closureTrend) {
        this.closureTrend = closureTrend;
    }

    public String getClosureTrendTone() {
        return closureTrendTone;
    }

    public void setClosureTrendTone(String closureTrendTone) {
        this.closureTrendTone = closureTrendTone;
    }

    public long getCreatedToday() {
        return createdToday;
    }

    public void setCreatedToday(long createdToday) {
        this.createdToday = createdToday;
    }

    public long getResolvedWeek() {
        return resolvedWeek;
    }

    public void setResolvedWeek(long resolvedWeek) {
        this.resolvedWeek = resolvedWeek;
    }

    public long getTotalResolved() {
        return totalResolved;
    }

    public void setTotalResolved(long totalResolved) {
        this.totalResolved = totalResolved;
    }

    public String getAvgLabel() {
        return avgLabel;
    }

    public void setAvgLabel(String avgLabel) {
        this.avgLabel = avgLabel;
    }
}
