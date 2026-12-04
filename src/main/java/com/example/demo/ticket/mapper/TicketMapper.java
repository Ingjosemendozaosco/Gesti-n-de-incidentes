package com.example.demo.ticket.mapper;

import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.util.SlaCalculator;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.mapper.UserMapper;
import com.example.demo.ticket.dto.AttachmentView;
import com.example.demo.ticket.dto.AuditView;
import com.example.demo.ticket.dto.CommentView;
import com.example.demo.ticket.dto.TagView;
import com.example.demo.ticket.dto.TicketCardView;
import com.example.demo.ticket.dto.TicketDetailView;
import com.example.demo.ticket.entity.AuditEntry;
import com.example.demo.ticket.entity.Tag;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.entity.TicketAttachment;
import com.example.demo.ticket.entity.TicketComment;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Component
public class TicketMapper {

    private final UserMapper userMapper;

    public TicketMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public TicketCardView toCard(Ticket ticket) {
        TicketCardView view = new TicketCardView();
        view.setId(ticket.getId());
        view.setCode(ticket.getCode());
        view.setTitle(ticket.getTitle());
        view.setTypeLabel(ticket.getType().getLabel());
        view.setTypeKey(ticket.getType().getKey());
        view.setTypeIcon(ticket.getType().getIcon());
        view.setPriorityLabel(ticket.getPriority().getLabel());
        view.setPriorityKey(ticket.getPriority().getKey());
        view.setStatusLabel(ticket.getStatus().getShortLabel());
        view.setStatusKey(ticket.getStatus().getKey());
        view.setBlocked(ticket.isBlocked());
        view.setCritical(ticket.getPriority() == com.example.demo.shared.domain.Priority.CRITICAL);
        view.setClient(ticket.getClient());
        view.setRepositoryUrl(ticket.getRepositoryUrl());
        if (ticket.getProject() != null) {
            view.setProjectName(ticket.getProject().getName());
            view.setProjectColor(ticket.getProject().getColor());
        }
        if (ticket.getAssignee() != null) {
            view.setAssigned(true);
            view.setAssigneeName(ticket.getAssignee().getName());
            view.setAssigneeInitials(ticket.getAssignee().getInitials());
            view.setAssigneeColor(ticket.getAssignee().getAvatarColor());
        }
        view.setTags(ticket.getTags().stream()
                .sorted(Comparator.comparing(Tag::getName))
                .map(this::toTag)
                .collect(Collectors.toList()));
        SlaCalculator.SlaView sla = SlaCalculator.compute(
                ticket.getCreatedAt(), ticket.getDueAt(), ticket.getResolvedAt(), ticket.getStatus());
        view.setDueLabel(sla.label());
        view.setSlaState(sla.state());
        if (ticket.getDueAt() != null && ticket.getStatus() != TicketStatus.RESOLVED) {
            view.setDueAtMillis(ticket.getDueAt().atZone(java.time.ZoneId.systemDefault())
                    .toInstant().toEpochMilli());
        }
        int dodDone = (ticket.isDodTested() ? 1 : 0)
                + (ticket.isDodReviewed() ? 1 : 0)
                + (ticket.isDodDocumented() ? 1 : 0);
        view.setDodDone(dodDone);
        view.setDodPercent(dodDone * 100 / 3);
        view.setUpdatedLabel(TimeUtils.relative(ticket.getUpdatedAt()));
        view.setCreatedAtLabel(TimeUtils.dateTime(ticket.getCreatedAt()));
        return view;
    }

    public TagView toTag(Tag tag) {
        TagView view = new TagView();
        view.setName(tag.getName());
        view.setDisplay("#" + tag.getName());
        view.setColor(tag.getColor());
        return view;
    }

    public CommentView toComment(TicketComment comment) {
        CommentView view = new CommentView();
        view.setId(comment.getId());
        view.setAuthorName(comment.getAuthor().getName());
        view.setAuthorInitials(comment.getAuthor().getInitials());
        view.setAuthorColor(comment.getAuthor().getAvatarColor());
        view.setAuthorRole(comment.getAuthor().getSpecialty().getLabel());
        view.setBody(comment.getBody());
        view.setInternal(comment.getVisibility() == com.example.demo.shared.domain.CommentVisibility.INTERNAL);
        view.setVisibilityLabel(comment.getVisibility().getLabel());
        view.setCreatedAtLabel(TimeUtils.relative(comment.getCreatedAt()));
        return view;
    }

    public AuditView toAudit(AuditEntry entry) {
        AuditView view = new AuditView();
        view.setId(entry.getId());
        if (entry.getActor() != null) {
            view.setActorName(entry.getActor().getName());
            view.setActorInitials(entry.getActor().getInitials());
            view.setActorColor(entry.getActor().getAvatarColor());
        } else {
            view.setActorName("Sistema");
            view.setActorInitials("SY");
            view.setActorColor("#64748B");
        }
        view.setAction(entry.getAction());
        view.setDetail(entry.getDetail());
        view.setCategory(auditCategory(entry.getAction(), entry.getDetail()));
        view.setCreatedAtLabel(TimeUtils.relative(entry.getCreatedAt()));
        if (entry.getTicket() != null) {
            view.setTicketCode(entry.getTicket().getCode());
            view.setTicketId(entry.getTicket().getId());
        }
        return view;
    }

    /**
     * Clasifica la auditoría para las pestañas Todo | Estados | Comentarios | Tiempo.
     * Se deriva del texto para no migrar datos históricos.
     */
    private String auditCategory(String action, String detail) {
        String text = ((action == null ? "" : action) + " " + (detail == null ? "" : detail))
                .toLowerCase(Locale.ROOT);
        if (text.contains("cronómetro") || text.contains("tiempo invertido") || text.contains("sesión")) {
            return "time";
        }
        if (text.contains("comentó") || text.contains("nota") || text.contains("mencionó")) {
            return "comment";
        }
        if (text.contains("estado") || text.contains("resolvió") || text.contains("→")) {
            return "status";
        }
        return "other";
    }

    public AttachmentView toAttachment(TicketAttachment attachment) {
        AttachmentView view = new AttachmentView();
        view.setId(attachment.getId());
        view.setFilename(attachment.getOriginalName());
        view.setSizeLabel(TimeUtils.fileSize(attachment.getSizeBytes()));
        view.setUrl("/uploads/" + attachment.getStoredName());
        view.setUploadedLabel(TimeUtils.relative(attachment.getUploadedAt()));
        String extension = "";
        int dot = attachment.getOriginalName().lastIndexOf('.');
        if (dot >= 0) {
            extension = attachment.getOriginalName().substring(dot + 1).toLowerCase(Locale.ROOT);
        }
        view.setExtension(extension);
        String contentType = attachment.getContentType() == null ? "" : attachment.getContentType();
        String kind;
        if (contentType.startsWith("image/")) {
            kind = "image";
        } else if (contentType.startsWith("video/") || extension.matches("mp4|webm|mov|m4v")) {
            kind = "video";
        } else if (extension.matches("log|txt|out|err")) {
            kind = "log";
        } else if (extension.equals("json") || extension.equals("xml") || extension.equals("yml")
                || extension.equals("yaml")) {
            kind = "json";
        } else if (extension.matches("zip|rar|7z|tar|gz")) {
            kind = "archive";
        } else {
            kind = "file";
        }
        view.setKind(kind);
        return view;
    }

    public TicketDetailView toDetail(Ticket ticket, List<TicketComment> comments,
                                     List<TicketAttachment> attachments, List<AuditEntry> audit) {
        TicketDetailView view = new TicketDetailView();
        view.setId(ticket.getId());
        view.setCode(ticket.getCode());
        view.setTitle(ticket.getTitle());
        view.setDescription(ticket.getDescription());
        view.setReproductionSteps(ticket.getReproductionSteps());
        view.setTypeLabel(ticket.getType().getLabel());
        view.setTypeKey(ticket.getType().getKey());
        view.setTypeIcon(ticket.getType().getIcon());
        view.setPriorityLabel(ticket.getPriority().getLabel());
        view.setPriorityKey(ticket.getPriority().getKey());
        view.setStatusLabel(ticket.getStatus().getLabel());
        view.setStatusKey(ticket.getStatus().getKey());
        view.setStatusBadgeLabel(ticket.getStatus().getShortLabel());
        view.setBlocked(ticket.isBlocked());
        view.setResolved(ticket.getStatus() == TicketStatus.RESOLVED);
        view.setClient(ticket.getClient());
        view.setRepositoryUrl(ticket.getRepositoryUrl());
        if (ticket.getProject() != null) {
            view.setProjectId(ticket.getProject().getId());
            view.setProjectName(ticket.getProject().getName());
            view.setProjectColor(ticket.getProject().getColor());
            view.setProjectKey(ticket.getProject().getProjectKey());
        }
        view.setAssignee(userMapper.toView(ticket.getAssignee()));
        view.setReporter(userMapper.toView(ticket.getReporter()));
        view.setReviewer(userMapper.toView(ticket.getReviewer()));
        view.setTags(ticket.getTags().stream()
                .sorted(Comparator.comparing(Tag::getName))
                .map(this::toTag)
                .collect(Collectors.toList()));
        view.setTagsText(ticket.getTags().stream()
                .sorted(Comparator.comparing(Tag::getName))
                .map(Tag::getName)
                .collect(Collectors.joining(", ")));
        view.setAttachments(attachments.stream().map(this::toAttachment).collect(Collectors.toList()));

        List<CommentView> publicComments = comments.stream()
                .filter(c -> c.getVisibility() == com.example.demo.shared.domain.CommentVisibility.PUBLIC)
                .map(this::toComment)
                .collect(Collectors.toList());
        List<CommentView> internalNotes = comments.stream()
                .filter(c -> c.getVisibility() == com.example.demo.shared.domain.CommentVisibility.INTERNAL)
                .map(this::toComment)
                .collect(Collectors.toList());
        view.setComments(publicComments);
        view.setInternalNotes(internalNotes);
        view.setPublicCommentCount(publicComments.size());
        view.setInternalNoteCount(internalNotes.size());
        view.setAudit(audit.stream().map(this::toAudit).collect(Collectors.toList()));

        SlaCalculator.SlaView sla = SlaCalculator.compute(
                ticket.getCreatedAt(), ticket.getDueAt(), ticket.getResolvedAt(), ticket.getStatus());
        view.setSlaState(sla.state());
        view.setSlaLabel(sla.label());
        view.setSlaPercent(sla.percent());
        view.setSlaDetail(sla.detail());
        view.setDueLabel(ticket.getDueAt() == null ? "Sin SLA definido" : TimeUtils.fullDateTime(ticket.getDueAt()));
        view.setCreatedAtLabel(TimeUtils.fullDateTime(ticket.getCreatedAt()));
        view.setUpdatedLabel(TimeUtils.relative(ticket.getUpdatedAt()));
        view.setResolvedAtLabel(ticket.getResolvedAt() == null
                ? null : TimeUtils.fullDateTime(ticket.getResolvedAt()));
        view.setTimeSpentMinutes(ticket.getTimeSpentMinutes());
        view.setTimeSpentSeconds((int) ticket.getTotalSpentSeconds());
        view.setTimeSpentLabel(TimeUtils.preciseDurationLabel(ticket.getTotalSpentSeconds()));
        view.setTimeTrackingActive(ticket.getTimeTrackingStartAt() != null);
        view.setTimeTrackingStartLabel(ticket.getTimeTrackingStartAt() == null
                ? null : TimeUtils.dateTime(ticket.getTimeTrackingStartAt()));
        view.setTimeTrackingStartMillis(ticket.getTimeTrackingStartAt() == null ? 0
                : ticket.getTimeTrackingStartAt().atZone(java.time.ZoneId.systemDefault())
                        .toInstant().toEpochMilli());
        view.setTimeTrackingEndLabel(ticket.getTimeTrackingEndAt() == null
                ? null : TimeUtils.dateTime(ticket.getTimeTrackingEndAt()));
        view.setTimeTrackingByName(ticket.getTimeTrackingBy() == null
                ? null : ticket.getTimeTrackingBy().getName());

        // Bloques "Pro": Git/PR, contexto técnico, duplicados y enlace público.
        view.setBranchName(ticket.getBranchName());
        view.setCommitSummary(ticket.getCommitSummary());
        view.setPullRequestUrl(ticket.getPullRequestUrl());
        view.setPullRequestState(ticket.getPullRequestState());
        view.setPullRequestLabel(pullRequestLabel(ticket.getPullRequestState()));
        view.setPreviewUrl(ticket.getPreviewUrl());
        view.setOsInfo(ticket.getOsInfo());
        view.setBrowserInfo(ticket.getBrowserInfo());
        view.setDeviceInfo(ticket.getDeviceInfo());
        view.setResolutionInfo(ticket.getResolutionInfo());
        view.setConsoleErrors(ticket.getConsoleErrors());
        view.setDodTested(ticket.isDodTested());
        view.setDodReviewed(ticket.isDodReviewed());
        view.setDodDocumented(ticket.isDodDocumented());
        view.setDodComplete(ticket.isDodTested() && ticket.isDodReviewed() && ticket.isDodDocumented());
        view.setDuplicateCount(ticket.getDuplicateCount());
        view.setImpactSummary(ticket.getImpactSummary());
        view.setImpactLabel(impactLabel(ticket.getDuplicateCount(), ticket.getImpactSummary()));
        if (ticket.getParentTicket() != null) {
            view.setParentTicketId(ticket.getParentTicket().getId());
            view.setParentTicketCode(ticket.getParentTicket().getCode());
        }
        view.setPublicToken(ticket.getPublicToken());
        view.setCriticalSlaBreached(ticket.getPriority() == com.example.demo.shared.domain.Priority.CRITICAL
                && "breached".equals(sla.state()));
        return view;
    }

    private String pullRequestLabel(String state) {
        if (state == null || state.isBlank()) {
            return null;
        }
        return switch (state.toUpperCase(Locale.ROOT)) {
            case "OPEN" -> "PR abierta";
            case "MERGED" -> "PR fusionada";
            case "DRAFT" -> "Borrador de PR";
            case "CLOSED" -> "PR cerrada";
            default -> state;
        };
    }

    private String impactLabel(int duplicateCount, String impactSummary) {
        boolean hasSummary = impactSummary != null && !impactSummary.isBlank();
        if (duplicateCount <= 0) {
            return hasSummary ? impactSummary : null;
        }
        return hasSummary
                ? duplicateCount + " reportes · " + impactSummary
                : duplicateCount + " reportes vinculados";
    }
}
