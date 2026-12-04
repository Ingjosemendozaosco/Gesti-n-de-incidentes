package com.example.demo.team.dto;

import com.example.demo.ticket.dto.TicketCardView;

import java.util.ArrayList;
import java.util.List;

public class TeamMemberView {

    private UserView user;
    private List<TicketCardView> tickets = new ArrayList<>();
    private List<TicketCardView> reviewQueue = new ArrayList<>();
    private int workloadPercent;

    public UserView getUser() {
        return user;
    }

    public void setUser(UserView user) {
        this.user = user;
    }

    public List<TicketCardView> getTickets() {
        return tickets;
    }

    public void setTickets(List<TicketCardView> tickets) {
        this.tickets = tickets;
    }

    public List<TicketCardView> getReviewQueue() {
        return reviewQueue;
    }

    public void setReviewQueue(List<TicketCardView> reviewQueue) {
        this.reviewQueue = reviewQueue;
    }

    public int getWorkloadPercent() {
        return workloadPercent;
    }

    public void setWorkloadPercent(int workloadPercent) {
        this.workloadPercent = workloadPercent;
    }
}
