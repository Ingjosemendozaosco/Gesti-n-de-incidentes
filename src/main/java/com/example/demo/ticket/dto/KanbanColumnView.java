package com.example.demo.ticket.dto;

import java.util.ArrayList;
import java.util.List;

public class KanbanColumnView {

    private String statusKey;
    private String label;
    private String badgeLabel;
    private int count;
    private List<TicketCardView> tickets = new ArrayList<>();

    public String getStatusKey() {
        return statusKey;
    }

    public void setStatusKey(String statusKey) {
        this.statusKey = statusKey;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getBadgeLabel() {
        return badgeLabel;
    }

    public void setBadgeLabel(String badgeLabel) {
        this.badgeLabel = badgeLabel;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<TicketCardView> getTickets() {
        return tickets;
    }

    public void setTickets(List<TicketCardView> tickets) {
        this.tickets = tickets;
    }
}
