package com.example.demo.ticket.dto;

import com.example.demo.team.dto.UserView;
import com.example.demo.shared.domain.TicketStatus;

import java.util.ArrayList;
import java.util.List;

public class TicketDetailView {

    private Long id;
    private String code;
    private String title;
    private String description;
    private String reproductionSteps;
    private String typeLabel;
    private String typeKey;
    private String typeIcon;
    private String priorityLabel;
    private String priorityKey;
    private String statusLabel;
    private String statusKey;
    private String statusBadgeLabel;
    private boolean blocked;
    private Long projectId;
    private String projectName;
    private String projectColor;
    private String projectKey;
    private String client;
    private UserView assignee;
    private UserView reporter;
    private UserView reviewer;
    private List<TagView> tags = new ArrayList<>();
    private List<AttachmentView> attachments = new ArrayList<>();
    private List<CommentView> comments = new ArrayList<>();
    private List<CommentView> internalNotes = new ArrayList<>();
    private List<AuditView> audit = new ArrayList<>();
    private String createdAtLabel;
    private String updatedLabel;
    private String resolvedAtLabel;
    private String dueLabel;
    private String slaState;
    private String slaLabel;
    private String slaDetail;
    private int slaPercent;
    private String timeSpentLabel;
    private int timeSpentMinutes;
    private int timeSpentSeconds;
    private boolean timeTrackingActive;
    private boolean canStartTimer;
    private boolean canStopTimer;
    private boolean canManageProperties;
    private boolean canEditDetails;
    private boolean canManageDod;
    private boolean canViewInternalNotes;
    private boolean canMergeDuplicates;
    private List<TicketTransitionView> transitions = new ArrayList<>();
    private List<TicketStatus> allowedStatuses = new ArrayList<>();
    private long wipCount;
    private boolean slaUnder30Minutes;
    private boolean autoDocumented;
    private String timeTrackingStartLabel;
    private long timeTrackingStartMillis;
    private String timeTrackingEndLabel;
    private String timeTrackingByName;
    private long publicCommentCount;
    private long internalNoteCount;
    private String tagsText;
    private boolean resolved;

    /* Git / PR, contexto técnico, duplicados y enlace público. */
    private String branchName;
    private String commitSummary;
    private String repositoryUrl;
    private String pullRequestUrl;
    private String pullRequestState;
    private String pullRequestLabel;
    private String previewUrl;
    private String osInfo;
    private String browserInfo;
    private String deviceInfo;
    private String resolutionInfo;
    private String consoleErrors;
    private boolean dodTested;
    private boolean dodReviewed;
    private boolean dodDocumented;
    private boolean dodComplete;
    private int duplicateCount;
    private String impactSummary;
    private String impactLabel;
    private Long parentTicketId;
    private String parentTicketCode;
    private List<TicketCardView> duplicateChildren = new ArrayList<>();
    private String publicToken;
    private boolean criticalSlaBreached;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReproductionSteps() {
        return reproductionSteps;
    }

    public void setReproductionSteps(String reproductionSteps) {
        this.reproductionSteps = reproductionSteps;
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

    public String getStatusBadgeLabel() {
        return statusBadgeLabel;
    }

    public void setStatusBadgeLabel(String statusBadgeLabel) {
        this.statusBadgeLabel = statusBadgeLabel;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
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

    public String getProjectKey() {
        return projectKey;
    }

    public void setProjectKey(String projectKey) {
        this.projectKey = projectKey;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public UserView getAssignee() {
        return assignee;
    }

    public void setAssignee(UserView assignee) {
        this.assignee = assignee;
    }

    public UserView getReporter() {
        return reporter;
    }

    public void setReporter(UserView reporter) {
        this.reporter = reporter;
    }

    public UserView getReviewer() {
        return reviewer;
    }

    public void setReviewer(UserView reviewer) {
        this.reviewer = reviewer;
    }

    public List<TagView> getTags() {
        return tags;
    }

    public void setTags(List<TagView> tags) {
        this.tags = tags;
    }

    public List<AttachmentView> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<AttachmentView> attachments) {
        this.attachments = attachments;
    }

    public List<CommentView> getComments() {
        return comments;
    }

    public void setComments(List<CommentView> comments) {
        this.comments = comments;
    }

    public List<CommentView> getInternalNotes() {
        return internalNotes;
    }

    public void setInternalNotes(List<CommentView> internalNotes) {
        this.internalNotes = internalNotes;
    }

    public List<AuditView> getAudit() {
        return audit;
    }

    public void setAudit(List<AuditView> audit) {
        this.audit = audit;
    }

    public String getCreatedAtLabel() {
        return createdAtLabel;
    }

    public void setCreatedAtLabel(String createdAtLabel) {
        this.createdAtLabel = createdAtLabel;
    }

    public String getUpdatedLabel() {
        return updatedLabel;
    }

    public void setUpdatedLabel(String updatedLabel) {
        this.updatedLabel = updatedLabel;
    }

    public String getResolvedAtLabel() {
        return resolvedAtLabel;
    }

    public void setResolvedAtLabel(String resolvedAtLabel) {
        this.resolvedAtLabel = resolvedAtLabel;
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

    public String getSlaLabel() {
        return slaLabel;
    }

    public void setSlaLabel(String slaLabel) {
        this.slaLabel = slaLabel;
    }

    public String getSlaDetail() {
        return slaDetail;
    }

    public void setSlaDetail(String slaDetail) {
        this.slaDetail = slaDetail;
    }

    public int getSlaPercent() {
        return slaPercent;
    }

    public void setSlaPercent(int slaPercent) {
        this.slaPercent = slaPercent;
    }

    public String getTimeSpentLabel() {
        return timeSpentLabel;
    }

    public void setTimeSpentLabel(String timeSpentLabel) {
        this.timeSpentLabel = timeSpentLabel;
    }

    public int getTimeSpentMinutes() {
        return timeSpentMinutes;
    }

    public void setTimeSpentMinutes(int timeSpentMinutes) {
        this.timeSpentMinutes = timeSpentMinutes;
    }

    public int getTimeSpentSeconds() {
        return timeSpentSeconds;
    }

    public void setTimeSpentSeconds(int timeSpentSeconds) {
        this.timeSpentSeconds = timeSpentSeconds;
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

    public boolean isCanManageProperties() {
        return canManageProperties;
    }

    public void setCanManageProperties(boolean canManageProperties) {
        this.canManageProperties = canManageProperties;
    }

    public boolean isCanEditDetails() {
        return canEditDetails;
    }

    public void setCanEditDetails(boolean canEditDetails) {
        this.canEditDetails = canEditDetails;
    }

    public boolean isCanManageDod() {
        return canManageDod;
    }

    public void setCanManageDod(boolean canManageDod) {
        this.canManageDod = canManageDod;
    }

    public boolean isCanViewInternalNotes() {
        return canViewInternalNotes;
    }

    public void setCanViewInternalNotes(boolean canViewInternalNotes) {
        this.canViewInternalNotes = canViewInternalNotes;
    }

    public boolean isCanMergeDuplicates() {
        return canMergeDuplicates;
    }

    public void setCanMergeDuplicates(boolean canMergeDuplicates) {
        this.canMergeDuplicates = canMergeDuplicates;
    }

    public List<TicketTransitionView> getTransitions() { return transitions; }
    public void setTransitions(List<TicketTransitionView> transitions) { this.transitions = transitions; }

    public List<TicketStatus> getAllowedStatuses() { return allowedStatuses; }
    public void setAllowedStatuses(List<TicketStatus> allowedStatuses) { this.allowedStatuses = allowedStatuses; }

    public long getWipCount() { return wipCount; }
    public void setWipCount(long wipCount) { this.wipCount = wipCount; }

    public boolean isSlaUnder30Minutes() { return slaUnder30Minutes; }
    public void setSlaUnder30Minutes(boolean slaUnder30Minutes) { this.slaUnder30Minutes = slaUnder30Minutes; }

    public boolean isAutoDocumented() { return autoDocumented; }
    public void setAutoDocumented(boolean autoDocumented) { this.autoDocumented = autoDocumented; }

    public String getTimeTrackingStartLabel() {
        return timeTrackingStartLabel;
    }

    public void setTimeTrackingStartLabel(String timeTrackingStartLabel) {
        this.timeTrackingStartLabel = timeTrackingStartLabel;
    }

    public long getTimeTrackingStartMillis() {
        return timeTrackingStartMillis;
    }

    public void setTimeTrackingStartMillis(long timeTrackingStartMillis) {
        this.timeTrackingStartMillis = timeTrackingStartMillis;
    }

    public String getTimeTrackingEndLabel() {
        return timeTrackingEndLabel;
    }

    public void setTimeTrackingEndLabel(String timeTrackingEndLabel) {
        this.timeTrackingEndLabel = timeTrackingEndLabel;
    }

    public String getTimeTrackingByName() {
        return timeTrackingByName;
    }

    public void setTimeTrackingByName(String timeTrackingByName) {
        this.timeTrackingByName = timeTrackingByName;
    }

    public long getPublicCommentCount() {
        return publicCommentCount;
    }

    public void setPublicCommentCount(long publicCommentCount) {
        this.publicCommentCount = publicCommentCount;
    }

    public long getInternalNoteCount() {
        return internalNoteCount;
    }

    public void setInternalNoteCount(long internalNoteCount) {
        this.internalNoteCount = internalNoteCount;
    }

    public String getTagsText() {
        return tagsText;
    }

    public void setTagsText(String tagsText) {
        this.tagsText = tagsText;
    }

    public boolean isResolved() {
        return resolved;
    }

    public void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getCommitSummary() {
        return commitSummary;
    }

    public void setCommitSummary(String commitSummary) {
        this.commitSummary = commitSummary;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }

    public String getPullRequestUrl() {
        return pullRequestUrl;
    }

    public void setPullRequestUrl(String pullRequestUrl) {
        this.pullRequestUrl = pullRequestUrl;
    }

    public String getPullRequestState() {
        return pullRequestState;
    }

    public void setPullRequestState(String pullRequestState) {
        this.pullRequestState = pullRequestState;
    }

    public String getPullRequestLabel() {
        return pullRequestLabel;
    }

    public void setPullRequestLabel(String pullRequestLabel) {
        this.pullRequestLabel = pullRequestLabel;
    }

    public String getPreviewUrl() {
        return previewUrl;
    }

    public void setPreviewUrl(String previewUrl) {
        this.previewUrl = previewUrl;
    }

    public String getOsInfo() {
        return osInfo;
    }

    public void setOsInfo(String osInfo) {
        this.osInfo = osInfo;
    }

    public String getBrowserInfo() {
        return browserInfo;
    }

    public void setBrowserInfo(String browserInfo) {
        this.browserInfo = browserInfo;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getResolutionInfo() {
        return resolutionInfo;
    }

    public void setResolutionInfo(String resolutionInfo) {
        this.resolutionInfo = resolutionInfo;
    }

    public String getConsoleErrors() {
        return consoleErrors;
    }

    public void setConsoleErrors(String consoleErrors) {
        this.consoleErrors = consoleErrors;
    }

    public boolean isDodTested() {
        return dodTested;
    }

    public void setDodTested(boolean dodTested) {
        this.dodTested = dodTested;
        updateDodComplete();
    }

    public boolean isDodReviewed() {
        return dodReviewed;
    }

    public void setDodReviewed(boolean dodReviewed) {
        this.dodReviewed = dodReviewed;
        updateDodComplete();
    }

    public boolean isDodDocumented() {
        return dodDocumented;
    }

    public void setDodDocumented(boolean dodDocumented) {
        this.dodDocumented = dodDocumented;
        updateDodComplete();
    }

    public boolean isDodComplete() {
        return dodComplete;
    }

    public void setDodComplete(boolean dodComplete) {
        this.dodComplete = dodComplete;
    }

    private void updateDodComplete() {
        this.dodComplete = dodTested && dodReviewed && dodDocumented;
    }

    public int getDuplicateCount() {
        return duplicateCount;
    }

    public void setDuplicateCount(int duplicateCount) {
        this.duplicateCount = duplicateCount;
    }

    public String getImpactSummary() {
        return impactSummary;
    }

    public void setImpactSummary(String impactSummary) {
        this.impactSummary = impactSummary;
    }

    public String getImpactLabel() {
        return impactLabel;
    }

    public void setImpactLabel(String impactLabel) {
        this.impactLabel = impactLabel;
    }

    public Long getParentTicketId() {
        return parentTicketId;
    }

    public void setParentTicketId(Long parentTicketId) {
        this.parentTicketId = parentTicketId;
    }

    public String getParentTicketCode() {
        return parentTicketCode;
    }

    public void setParentTicketCode(String parentTicketCode) {
        this.parentTicketCode = parentTicketCode;
    }

    public List<TicketCardView> getDuplicateChildren() {
        return duplicateChildren;
    }

    public void setDuplicateChildren(List<TicketCardView> duplicateChildren) {
        this.duplicateChildren = duplicateChildren;
    }

    public String getPublicToken() {
        return publicToken;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
    }

    /** Progreso aproximado para el enlace público del cliente. */
    public int getProgressPercent() {
        String key = statusKey == null ? "" : statusKey;
        return switch (key) {
            case "analysis" -> 35;
            case "development" -> 60;
            case "review" -> 85;
            case "resolved" -> 100;
            default -> 15;
        };
    }

    public boolean isCriticalSlaBreached() {
        return criticalSlaBreached;
    }

    public void setCriticalSlaBreached(boolean criticalSlaBreached) {
        this.criticalSlaBreached = criticalSlaBreached;
    }
}
