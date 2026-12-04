package com.example.demo.dashboard.dto;

import com.example.demo.ticket.dto.AuditView;

import java.util.ArrayList;
import java.util.List;

public class DashboardView {

    private String todayLabel;
    private String greetingName;
    private String displayName;
    private String teamName;
    private List<KpiView> kpis = new ArrayList<>();
    private FeaturedDevView featuredDev;
    private List<DailyBarView> dailyBars = new ArrayList<>();
    private long resolvedLast7Days;
    private String resolvedTrend;
    private String resolvedTrendTone;
    private List<AlertItemView> alerts = new ArrayList<>();
    private long criticalUnassigned;
    private long slaSoon;
    private long reviewCount;
    private CalendarView calendar;
    private List<WorkloadView> workload = new ArrayList<>();
    private ExecutiveSummaryView summary;
    private List<AuditView> activities = new ArrayList<>();
    private String sprintName;
    private long openTickets;
    private long slaBreached;
    private Long lastPausedTicketId;
    private String lastPausedTicketCode;
    private String lastPausedTicketTitle;
    private String lastPausedTicketLabel;

    public String getTodayLabel() {
        return todayLabel;
    }

    public void setTodayLabel(String todayLabel) {
        this.todayLabel = todayLabel;
    }

    public String getGreetingName() {
        return greetingName;
    }

    public void setGreetingName(String greetingName) {
        this.greetingName = greetingName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public List<KpiView> getKpis() {
        return kpis;
    }

    public void setKpis(List<KpiView> kpis) {
        this.kpis = kpis;
    }

    public FeaturedDevView getFeaturedDev() {
        return featuredDev;
    }

    public void setFeaturedDev(FeaturedDevView featuredDev) {
        this.featuredDev = featuredDev;
    }

    public List<DailyBarView> getDailyBars() {
        return dailyBars;
    }

    public void setDailyBars(List<DailyBarView> dailyBars) {
        this.dailyBars = dailyBars;
    }

    public long getResolvedLast7Days() {
        return resolvedLast7Days;
    }

    public void setResolvedLast7Days(long resolvedLast7Days) {
        this.resolvedLast7Days = resolvedLast7Days;
    }

    public String getResolvedTrend() {
        return resolvedTrend;
    }

    public void setResolvedTrend(String resolvedTrend) {
        this.resolvedTrend = resolvedTrend;
    }

    public String getResolvedTrendTone() {
        return resolvedTrendTone;
    }

    public void setResolvedTrendTone(String resolvedTrendTone) {
        this.resolvedTrendTone = resolvedTrendTone;
    }

    public List<AlertItemView> getAlerts() {
        return alerts;
    }

    public void setAlerts(List<AlertItemView> alerts) {
        this.alerts = alerts;
    }

    public long getCriticalUnassigned() {
        return criticalUnassigned;
    }

    public void setCriticalUnassigned(long criticalUnassigned) {
        this.criticalUnassigned = criticalUnassigned;
    }

    public long getSlaSoon() {
        return slaSoon;
    }

    public void setSlaSoon(long slaSoon) {
        this.slaSoon = slaSoon;
    }

    public long getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(long reviewCount) {
        this.reviewCount = reviewCount;
    }

    public CalendarView getCalendar() {
        return calendar;
    }

    public void setCalendar(CalendarView calendar) {
        this.calendar = calendar;
    }

    public List<WorkloadView> getWorkload() {
        return workload;
    }

    public void setWorkload(List<WorkloadView> workload) {
        this.workload = workload;
    }

    public ExecutiveSummaryView getSummary() {
        return summary;
    }

    public void setSummary(ExecutiveSummaryView summary) {
        this.summary = summary;
    }

    public List<AuditView> getActivities() {
        return activities;
    }

    public void setActivities(List<AuditView> activities) {
        this.activities = activities;
    }

    public String getSprintName() {
        return sprintName;
    }

    public void setSprintName(String sprintName) {
        this.sprintName = sprintName;
    }

    public long getOpenTickets() {
        return openTickets;
    }

    public void setOpenTickets(long openTickets) {
        this.openTickets = openTickets;
    }

    public long getSlaBreached() {
        return slaBreached;
    }

    public void setSlaBreached(long slaBreached) {
        this.slaBreached = slaBreached;
    }

    public Long getLastPausedTicketId() {
        return lastPausedTicketId;
    }

    public void setLastPausedTicketId(Long lastPausedTicketId) {
        this.lastPausedTicketId = lastPausedTicketId;
    }

    public String getLastPausedTicketCode() {
        return lastPausedTicketCode;
    }

    public void setLastPausedTicketCode(String lastPausedTicketCode) {
        this.lastPausedTicketCode = lastPausedTicketCode;
    }

    public String getLastPausedTicketTitle() {
        return lastPausedTicketTitle;
    }

    public void setLastPausedTicketTitle(String lastPausedTicketTitle) {
        this.lastPausedTicketTitle = lastPausedTicketTitle;
    }

    public String getLastPausedTicketLabel() {
        return lastPausedTicketLabel;
    }

    public void setLastPausedTicketLabel(String lastPausedTicketLabel) {
        this.lastPausedTicketLabel = lastPausedTicketLabel;
    }
}
