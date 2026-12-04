package com.example.demo.ticket.dto;

import java.util.ArrayList;
import java.util.List;

public class TicketCardView {

    private Long id;
    private String code;
    private String title;
    private String typeLabel;
    private String typeKey;
    private String typeIcon;
    private String priorityLabel;
    private String priorityKey;
    private String statusLabel;
    private String statusKey;
    private String projectName;
    private String projectColor;
    private String assigneeName;
    private String assigneeInitials;
    private String assigneeColor;
    private boolean assigned;
    private List<TagView> tags = new ArrayList<>();
    private boolean blocked;
    private String dueLabel;
    private String slaState;
    private long dueAtMillis;
    private int dodDone;
    private int dodPercent;
    private String updatedLabel;
    private String createdAtLabel;
    private long commentCount;
    private boolean critical;
    private String client;
    private String repositoryUrl;
    private boolean timeTrackingActive;
    private boolean canStartTimer;
    private boolean canStopTimer;
    private boolean canEdit;
    private String timeTrackingByName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTypeLabel() {
        return typeLabel;
    }

    public void setTypeLabel(String typeLabel) {
        this.typeLabel = typeLabel;
    }

    public String getTypeKey() {
        return typeKey;
    }

    public void setTypeKey(String typeKey) {
        this.typeKey = typeKey;
    }

    public String getTypeIcon() {
        return typeIcon;
    }

    public void setTypeIcon(String typeIcon) {
        this.typeIcon = typeIcon;
    }

    public String getPriorityLabel() {
        return priorityLabel;
    }

    public void setPriorityLabel(String priorityLabel) {
        this.priorityLabel = priorityLabel;
    }

    public String getPriorityKey() {
        return priorityKey;
    }

    public void setPriorityKey(String priorityKey) {
        this.priorityKey = priorityKey;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public void setStatusLabel(String statusLabel) {
        this.statusLabel = statusLabel;
    }

    public String getStatusKey() {
        return statusKey;
    }

    public void setStatusKey(String statusKey) {
        this.statusKey = statusKey;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectColor() {
        return projectColor;
    }

    public void setProjectColor(String projectColor) {
        this.projectColor = projectColor;
    }

    public String getAssigneeName() {
        return assigneeName;
    }

    public void setAssigneeName(String assigneeName) {
        this.assigneeName = assigneeName;
    }

    public String getAssigneeInitials() {
        return assigneeInitials;
    }

    public void setAssigneeInitials(String assigneeInitials) {
        this.assigneeInitials = assigneeInitials;
    }

    public String getAssigneeColor() {
        return assigneeColor;
    }

    public void setAssigneeColor(String assigneeColor) {
        this.assigneeColor = assigneeColor;
    }

    public boolean isAssigned() {
        return assigned;
    }

    public void setAssigned(boolean assigned) {
        this.assigned = assigned;
    }

    public List<TagView> getTags() {
        return tags;
    }

    public void setTags(List<TagView> tags) {
        this.tags = tags;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public String getDueLabel() {
        return dueLabel;
    }

    public void setDueLabel(String dueLabel) {
        this.dueLabel = dueLabel;
    }

    public String getSlaState() {
        return slaState;
    }

    public void setSlaState(String slaState) {
        this.slaState = slaState;
    }

    public long getDueAtMillis() {
        return dueAtMillis;
    }

    public void setDueAtMillis(long dueAtMillis) {
        this.dueAtMillis = dueAtMillis;
    }

    public int getDodDone() {
        return dodDone;
    }

    public void setDodDone(int dodDone) {
        this.dodDone = dodDone;
    }

    public int getDodPercent() {
        return dodPercent;
    }

    public void setDodPercent(int dodPercent) {
        this.dodPercent = dodPercent;
    }

    public String getUpdatedLabel() {
        return updatedLabel;
    }

    public void setUpdatedLabel(String updatedLabel) {
        this.updatedLabel = updatedLabel;
    }

    public String getCreatedAtLabel() {
        return createdAtLabel;
    }

    public void setCreatedAtLabel(String createdAtLabel) {
        this.createdAtLabel = createdAtLabel;
    }

    public long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(long commentCount) {
        this.commentCount = commentCount;
    }

    public boolean isCritical() {
        return critical;
    }

    public void setCritical(boolean critical) {
        this.critical = critical;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }

    public boolean isTimeTrackingActive() {
        return timeTrackingActive;
    }

    public void setTimeTrackingActive(boolean timeTrackingActive) {
        this.timeTrackingActive = timeTrackingActive;
    }

    public boolean isCanStartTimer() {
        return canStartTimer;
    }

    public void setCanStartTimer(boolean canStartTimer) {
        this.canStartTimer = canStartTimer;
    }

    public boolean isCanStopTimer() {
        return canStopTimer;
    }

    public void setCanStopTimer(boolean canStopTimer) {
        this.canStopTimer = canStopTimer;
    }

    public boolean isCanEdit() {
        return canEdit;
    }

    public void setCanEdit(boolean canEdit) {
        this.canEdit = canEdit;
    }

    public String getTimeTrackingByName() {
        return timeTrackingByName;
    }

    public void setTimeTrackingByName(String timeTrackingByName) {
        this.timeTrackingByName = timeTrackingByName;
    }
}
