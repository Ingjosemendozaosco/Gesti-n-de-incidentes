package com.example.demo.ticket.dto;

public class AuditView {

    private Long id;
    private String actorName;
    private String actorInitials;
    private String actorColor;
    private String action;
    private String detail;
    private String createdAtLabel;
    private String ticketCode;
    private Long ticketId;
    /** Categoría para las pestañas: status | comment | time | other. */
    private String category;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getActorName() {
        return actorName;
    }

    public void setActorName(String actorName) {
        this.actorName = actorName;
    }

    public String getActorInitials() {
        return actorInitials;
    }

    public void setActorInitials(String actorInitials) {
        this.actorInitials = actorInitials;
    }

    public String getActorColor() {
        return actorColor;
    }

    public void setActorColor(String actorColor) {
        this.actorColor = actorColor;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getCreatedAtLabel() {
        return createdAtLabel;
    }

    public void setCreatedAtLabel(String createdAtLabel) {
        this.createdAtLabel = createdAtLabel;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
