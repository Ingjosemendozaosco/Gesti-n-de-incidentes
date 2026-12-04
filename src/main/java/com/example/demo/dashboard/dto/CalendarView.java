package com.example.demo.dashboard.dto;

import java.util.ArrayList;
import java.util.List;

public class CalendarView {

    private String monthLabel;
    private List<List<CalendarDayView>> weeks = new ArrayList<>();
    private int eventCount;
    private String sprintName;

    public String getMonthLabel() {
        return monthLabel;
    }

    public void setMonthLabel(String monthLabel) {
        this.monthLabel = monthLabel;
    }

    public List<List<CalendarDayView>> getWeeks() {
        return weeks;
    }

    public void setWeeks(List<List<CalendarDayView>> weeks) {
        this.weeks = weeks;
    }

    public int getEventCount() {
        return eventCount;
    }

    public void setEventCount(int eventCount) {
        this.eventCount = eventCount;
    }

    public String getSprintName() {
        return sprintName;
    }

    public void setSprintName(String sprintName) {
        this.sprintName = sprintName;
    }
}
