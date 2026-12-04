package com.example.demo.ticket.entity;

import com.example.demo.project.entity.Project;
import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.domain.TicketType;
import com.example.demo.team.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 5000)
    private String description;

    @Column(length = 6000)
    private String reproductionSteps;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status = TicketStatus.BACKLOG;

    @Column(nullable = false)
    private boolean blocked;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "ticket_tags",
            joinColumns = @JoinColumn(name = "ticket_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new LinkedHashSet<>();

    @Column(length = 120)
    private String client;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    private LocalDateTime dueAt;

    private LocalDateTime resolvedAt;

    @Column(nullable = false)
    private int timeSpentMinutes;

    /** Total exacto en segundos. El default permite ampliar tablas ya pobladas. */
    @Column(name = "time_spent_seconds", columnDefinition = "integer default 0")
    private int timeSpentSeconds = 0;

    /** Momento en que se inició el cronómetro de la sesión actual (null = detenido). */
    private LocalDateTime timeTrackingStartAt;

    /** Momento en que se detuvo por última vez el cronómetro. */
    private LocalDateTime timeTrackingEndAt;

    /** Usuario que inició el cronómetro; solo él puede detenerlo. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "time_tracking_by_id")
    private User timeTrackingBy;

    /* ------------------------------------------------------------------ *
     * Contexto técnico, Git/PR y trabajo "Pro" sobre el ticket.
     * ------------------------------------------------------------------ */

    @Column(length = 120)
    private String branchName;

    @Column(length = 240)
    private String commitSummary;

    @Column(length = 255)
    private String pullRequestUrl;

    @Column(length = 40)
    private String pullRequestState;

    @Column(length = 255)
    private String previewUrl;

    /** Repositorio GitHub donde se corrige este ticket. */
    @Column(length = 255)
    private String repositoryUrl;

    @Column(length = 80)
    private String osInfo;

    @Column(length = 80)
    private String browserInfo;

    @Column(length = 80)
    private String deviceInfo;

    @Column(length = 80)
    private String resolutionInfo;

    @Column(length = 2000)
    private String consoleErrors;

    @Column(nullable = false)
    private boolean dodTested;

    @Column(nullable = false)
    private boolean dodReviewed;

    @Column(nullable = false)
    private boolean dodDocumented;

    @Column(nullable = false)
    private int duplicateCount;

    @Column(length = 160)
    private String impactSummary;

    /** Ticket padre cuando este reporte se agrupó como duplicado. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_ticket_id")
    private Ticket parentTicket;

    /** Token público para el enlace de solo lectura del cliente. */
    @Column(length = 64, unique = true)
    private String publicToken;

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

    public TicketType getType() {
        return type;
    }

    public void setType(TicketType type) {
        this.type = type;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public User getAssignee() {
        return assignee;
    }

    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }

    public User getReporter() {
        return reporter;
    }

    public void setReporter(User reporter) {
        this.reporter = reporter;
    }

    public User getReviewer() {
        return reviewer;
    }

    public void setReviewer(User reviewer) {
        this.reviewer = reviewer;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void setTags(Set<Tag> tags) {
        this.tags = tags;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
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

    /**
     * Tiempo total exacto. Los tickets antiguos solo tenían minutos, así que se
     * reconstruyen como segundos completos cuando todavía no hay columna cargada.
     */
    public long getTotalSpentSeconds() {
        if (timeSpentSeconds > 0) {
            return timeSpentSeconds;
        }
        return (long) timeSpentMinutes * 60;
    }

    /** Suma una sesión sin perder los segundos y mantiene los minutos por compatibilidad. */
    public void addTrackedSeconds(long seconds) {
        long total = getTotalSpentSeconds() + Math.max(0, seconds);
        this.timeSpentSeconds = (int) Math.min(Integer.MAX_VALUE, total);
        this.timeSpentMinutes = (int) Math.min(Integer.MAX_VALUE, total / 60);
    }

    public LocalDateTime getTimeTrackingStartAt() {
        return timeTrackingStartAt;
    }

    public void setTimeTrackingStartAt(LocalDateTime timeTrackingStartAt) {
        this.timeTrackingStartAt = timeTrackingStartAt;
    }

    public LocalDateTime getTimeTrackingEndAt() {
        return timeTrackingEndAt;
    }

    public void setTimeTrackingEndAt(LocalDateTime timeTrackingEndAt) {
        this.timeTrackingEndAt = timeTrackingEndAt;
    }

    public User getTimeTrackingBy() {
        return timeTrackingBy;
    }

    public void setTimeTrackingBy(User timeTrackingBy) {
        this.timeTrackingBy = timeTrackingBy;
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

    public String getPreviewUrl() {
        return previewUrl;
    }

    public void setPreviewUrl(String previewUrl) {
        this.previewUrl = previewUrl;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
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
    }

    public boolean isDodReviewed() {
        return dodReviewed;
    }

    public void setDodReviewed(boolean dodReviewed) {
        this.dodReviewed = dodReviewed;
    }

    public boolean isDodDocumented() {
        return dodDocumented;
    }

    public void setDodDocumented(boolean dodDocumented) {
        this.dodDocumented = dodDocumented;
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

    public Ticket getParentTicket() {
        return parentTicket;
    }

    public void setParentTicket(Ticket parentTicket) {
        this.parentTicket = parentTicket;
    }

    public String getPublicToken() {
        return publicToken;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
    }
}
