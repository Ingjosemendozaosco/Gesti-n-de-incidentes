package com.example.demo.ticket.service;

import com.example.demo.admin.service.SystemSettingsService;
import com.example.demo.notification.service.NotificationService;
import com.example.demo.project.entity.Project;
import com.example.demo.project.repository.ProjectRepository;
import com.example.demo.shared.domain.CommentVisibility;
import com.example.demo.shared.domain.NotificationType;
import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.TeamRole;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.service.FileStorageService;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.entity.User;
import com.example.demo.team.repository.UserRepository;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.dto.ActiveTimerView;
import com.example.demo.ticket.dto.BulkActionForm;
import com.example.demo.ticket.dto.CommentForm;
import com.example.demo.ticket.dto.DefinitionOfDoneForm;
import com.example.demo.ticket.dto.KanbanColumnView;
import com.example.demo.ticket.dto.MeritView;
import com.example.demo.ticket.dto.PropertyForm;
import com.example.demo.ticket.dto.TicketCardView;
import com.example.demo.ticket.dto.TicketDetailView;
import com.example.demo.ticket.dto.TicketForm;
import com.example.demo.ticket.dto.TicketTransitionView;
import com.example.demo.ticket.entity.AuditEntry;
import com.example.demo.ticket.entity.Tag;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.entity.TicketAttachment;
import com.example.demo.ticket.entity.TicketComment;
import com.example.demo.ticket.mapper.TicketMapper;
import com.example.demo.ticket.repository.AuditEntryRepository;
import com.example.demo.ticket.repository.TagRepository;
import com.example.demo.ticket.repository.TicketAttachmentRepository;
import com.example.demo.ticket.repository.TicketCommentRepository;
import com.example.demo.ticket.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private static final String[] TAG_COLORS = {
            "#1D63ED", "#6366F1", "#10B981", "#F59E0B", "#0EA5E9", "#8B5CF6", "#EF4444", "#14B8A6"
    };

    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;
    private final TicketAttachmentRepository attachmentRepository;
    private final AuditEntryRepository auditRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TicketMapper ticketMapper;
    private final UserService userService;
    private final NotificationService notificationService;
    private final SystemSettingsService settingsService;
    private final FileStorageService fileStorageService;

    public TicketService(TicketRepository ticketRepository, TicketCommentRepository commentRepository,
                         TicketAttachmentRepository attachmentRepository, AuditEntryRepository auditRepository,
                         TagRepository tagRepository, UserRepository userRepository,
                         ProjectRepository projectRepository, TicketMapper ticketMapper, UserService userService,
                         NotificationService notificationService, SystemSettingsService settingsService,
                         FileStorageService fileStorageService) {
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.attachmentRepository = attachmentRepository;
        this.auditRepository = auditRepository;
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.ticketMapper = ticketMapper;
        this.userService = userService;
        this.notificationService = notificationService;
        this.settingsService = settingsService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<TicketCardView> filter(String filter, String query, Long projectId, Priority priority,
                                       Long assigneeId, TicketStatus status) {
        User current = userService.currentUser();
        String search = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Ticket> tickets = ticketRepository.findAllByOrderByUpdatedAtDesc();
        List<TicketCardView> cards = new ArrayList<>();
        for (Ticket ticket : tickets) {
            if (!matchesFilter(ticket, filter, current)) {
                continue;
            }
            if (projectId != null && (ticket.getProject() == null || !projectId.equals(ticket.getProject().getId()))) {
                continue;
            }
            if (priority != null && ticket.getPriority() != priority) {
                continue;
            }
            if (assigneeId != null) {
                if (assigneeId == 0L) {
                    if (ticket.getAssignee() != null) {
                        continue;
                    }
                } else if (ticket.getAssignee() == null || !assigneeId.equals(ticket.getAssignee().getId())) {
                    continue;
                }
            }
            if (status != null && ticket.getStatus() != status) {
                continue;
            }
            if (!search.isEmpty() && !matchesSearch(ticket, search)) {
                continue;
            }
            TicketCardView card = ticketMapper.toCard(ticket);
            long comments = commentRepository.countByTicketIdAndVisibility(ticket.getId(), CommentVisibility.PUBLIC)
                    + commentRepository.countByTicketIdAndVisibility(ticket.getId(), CommentVisibility.INTERNAL);
            card.setCommentCount(comments);
            applyTimerPermissions(card, ticket, current);
            cards.add(card);
        }
        return cards;
    }

    /**
     * Permisos del cronómetro para lista y Kanban, con las mismas reglas del detalle:
     * sin asignatario cualquiera puede iniciar; con asignatario solo él;
     * mientras corre, solo quien lo inició puede detenerlo.
     */
    private void applyTimerPermissions(TicketCardView card, Ticket ticket, User current) {
        Long currentId = current.getId();
        Long assigneeId = ticket.getAssignee() == null ? null : ticket.getAssignee().getId();
        User trackingBy = ticket.getTimeTrackingBy();
        Long trackingById = trackingBy == null ? null : trackingBy.getId();
        boolean running = ticket.getTimeTrackingStartAt() != null;

        card.setTimeTrackingActive(running);
        card.setTimeTrackingByName(trackingBy == null ? null : trackingBy.getDisplayName());
        card.setCanEdit(canEdit(ticket, current));
        card.setCanStartTimer(!running && ticket.getStatus().isActive()
                && (assigneeId == null || assigneeId.equals(currentId) || isAdmin(current)));
        if (!running) {
            card.setCanStopTimer(false);
        } else if (trackingById != null) {
            card.setCanStopTimer(trackingById.equals(currentId) || isAdmin(current));
        } else {
            card.setCanStopTimer(isAdmin(current) || assigneeId == null || assigneeId.equals(currentId));
        }
    }

    /* ------------------------------------------------------------------ *
     * Reglas de aislamiento entre usuarios.
     * - Admin: control total.
     * - Responsable: gestiona su ticket (si no se eligió uno, el creador queda asignado).
     * - Revisor: puede aprobar/rechazar y cerrar, pero no reasignar ni cambiar prioridad.
     * - Reportante / resto del equipo: solo lectura y comentarios públicos.
     * - Administrador: acceso de mantenimiento.
     * ------------------------------------------------------------------ */

    private boolean isAdmin(User user) {
        return user != null && user.getRole() == TeamRole.ADMIN;
    }

    private boolean isAssignee(Ticket ticket, User user) {
        return user != null && ticket.getAssignee() != null
                && ticket.getAssignee().getId().equals(user.getId());
    }

    private boolean isReporter(Ticket ticket, User user) {
        return user != null && ticket.getReporter() != null
                && ticket.getReporter().getId().equals(user.getId());
    }

    private boolean isReviewer(Ticket ticket, User user) {
        return user != null && ticket.getReviewer() != null
                && ticket.getReviewer().getId().equals(user.getId());
    }

    /** Propiedades, prioridad, etiquetas, bloqueo y reasignación: solo el responsable asignado. */
    private boolean canEdit(Ticket ticket, User user) {
        return isAssignee(ticket, user) || isReporter(ticket, user) || isAdmin(user);
    }

    /** Cambiar estado, resolver y actualizar el checklist de cierre. */
    private boolean canReview(Ticket ticket, User user) {
        return canEdit(ticket, user) || isReviewer(ticket, user);
    }

    /** Notas internas: solo participantes directos del ticket. */
    private boolean canSeeInternal(Ticket ticket, User user) {
        return isAdmin(user) || isAssignee(ticket, user) || isReviewer(ticket, user);
    }

    private void assertCanEdit(Ticket ticket, User user) {
        if (!canEdit(ticket, user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el responsable del ticket o un administrador pueden hacer este cambio.");
        }
    }

    private void assertCanReview(Ticket ticket, User user) {
        if (!canReview(ticket, user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el responsable, el revisor o un administrador pueden cambiar este ticket.");
        }
    }

    private void assertCanSeeInternal(Ticket ticket, User user) {
        if (!canSeeInternal(ticket, user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Las notas internas solo las ve el responsable, el revisor o un administrador.");
        }
    }

    private boolean matchesFilter(Ticket ticket, String filter, User current) {
        if (filter == null) {
            return true;
        }
        LocalDateTime now = LocalDateTime.now();
        return switch (filter) {
            case "mine" -> ticket.getAssignee() != null && ticket.getAssignee().getId().equals(current.getId());
            case "created" -> ticket.getReporter() != null && ticket.getReporter().getId().equals(current.getId());
            case "unassigned" -> ticket.getAssignee() == null && ticket.getStatus().isActive();
            case "critical" -> ticket.getPriority() == Priority.CRITICAL && ticket.getStatus().isActive();
            case "urgent" -> ticket.getStatus().isActive()
                    && (ticket.getPriority() == Priority.CRITICAL || ticket.getPriority() == Priority.HIGH);
            case "blocked" -> ticket.isBlocked() && ticket.getStatus().isActive();
            case "due" -> ticket.getStatus().isActive() && ticket.getDueAt() != null
                    && ticket.getDueAt().isAfter(now) && ticket.getDueAt().isBefore(now.plusHours(24));
            case "breached" -> ticket.getStatus().isActive() && ticket.getDueAt() != null
                    && ticket.getDueAt().isBefore(now);
            case "review", "qa" -> ticket.getStatus() == TicketStatus.REVIEW;
            case "resolved" -> ticket.getStatus() == TicketStatus.RESOLVED;
            default -> true;
        };
    }

    private boolean matchesSearch(Ticket ticket, String search) {
        if (contains(ticket.getCode(), search) || contains(ticket.getTitle(), search)
                || contains(ticket.getDescription(), search) || contains(ticket.getClient(), search)
                || contains(ticket.getStatus().getLabel(), search) || contains(ticket.getPriority().getLabel(), search)) {
            return true;
        }
        if (ticket.getAssignee() != null && (contains(ticket.getAssignee().getName(), search)
                || contains(ticket.getAssignee().getDisplayName(), search))) {
            return true;
        }
        return ticket.getTags().stream().anyMatch(tag -> contains(tag.getName(), search));
    }

    private boolean contains(String value, String search) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(search);
    }

    @Transactional
    public TicketDetailView detail(Long id) {
        Ticket ticket = getTicket(id);
        ensurePublicToken(ticket);

        User current = userService.currentUser();
        boolean canEdit = canEdit(ticket, current);
        boolean canReview = canReview(ticket, current);
        boolean canSeeInternal = canSeeInternal(ticket, current);

        List<TicketComment> comments = commentRepository.findByTicketIdOrderByCreatedAtAsc(id);
        if (!canSeeInternal) {
            // Un usuario ajeno al ticket no debe recibir las notas internas ni su contador.
            comments = comments.stream()
                    .filter(comment -> comment.getVisibility() != CommentVisibility.INTERNAL)
                    .toList();
        }
        List<TicketAttachment> attachments = attachmentRepository.findByTicketIdOrderByUploadedAtAsc(id);
        List<AuditEntry> audit = auditRepository.findByTicketIdOrderByCreatedAtDesc(id);
        TicketDetailView view = ticketMapper.toDetail(ticket, comments, attachments, audit);
        view.setDuplicateChildren(ticketRepository.findByParentTicketIdOrderByIdAsc(id).stream()
                .map(ticketMapper::toCard)
                .toList());

        Long currentId = current.getId();
        Long assigneeId = ticket.getAssignee() == null ? null : ticket.getAssignee().getId();
        Long trackingById = ticket.getTimeTrackingBy() == null ? null : ticket.getTimeTrackingBy().getId();
        boolean running = ticket.getTimeTrackingStartAt() != null;

        boolean canStart = !running && ticket.getStatus().isActive()
                && (assigneeId == null || assigneeId.equals(currentId) || isAdmin(current));
        boolean canStop;
        if (!running) {
            canStop = false;
        } else if (trackingById != null) {
            canStop = trackingById.equals(currentId) || isAdmin(current);
        } else {
            canStop = isAdmin(current) || assigneeId == null || assigneeId.equals(currentId);
        }
        view.setCanStartTimer(canStart);
        view.setCanStopTimer(canStop);
        view.setTimeTrackingActive(running);
        // Un ticket resuelto congela sus propiedades críticas y su checklist.
        view.setCanManageProperties(canReview && !ticket.getStatus().isActive() ? isAdmin(current) : canReview);
        view.setCanEditDetails(canEdit && (ticket.getStatus().isActive() || isAdmin(current)));
        view.setCanManageDod(canReview && ticket.getStatus().isActive());
        view.setCanViewInternalNotes(canSeeInternal);
        view.setCanMergeDuplicates(canEdit && ticket.getStatus().isActive());

        List<TicketTransitionView> transitions = availableTransitions(ticket, current);
        view.setTransitions(transitions);
        List<TicketStatus> allowed = new ArrayList<>();
        allowed.add(ticket.getStatus());
        transitions.stream()
                .map(TicketTransitionView::getTarget)
                .filter(java.util.Objects::nonNull)
                .map(TicketStatus::valueOf)
                .forEach(status -> { if (!allowed.contains(status)) allowed.add(status); });
        view.setAllowedStatuses(allowed);
        view.setWipCount(countWip());
        view.setSlaUnder30Minutes(ticket.getDueAt() != null && ticket.getStatus().isActive()
                && Duration.between(LocalDateTime.now(), ticket.getDueAt()).toMinutes() < 30);
        view.setAutoDocumented(hasPublicComment(ticket) && !ticket.isDodDocumented());
        if (view.isAutoDocumented()) {
            ticket.setDodDocumented(true);
            ticketRepository.save(ticket);
            view.setDodDocumented(true);
            view.setDodComplete(ticket.isDodTested() && ticket.isDodReviewed() && ticket.isDodDocumented());
        }
        return view;
    }

    /** Número de tickets en desarrollo que consumen cupo WIP (los bloqueados no cuentan). */
    private long countWip() {
        return ticketRepository.findAll().stream()
                .filter(t -> t.getStatus() == TicketStatus.DEVELOPMENT && !t.isBlocked())
                .count();
    }

    private boolean hasInternalNote(Ticket ticket) {
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId()).stream()
                .anyMatch(c -> c.getVisibility() == CommentVisibility.INTERNAL)
                || !attachmentRepository.findByTicketIdOrderByUploadedAtAsc(ticket.getId()).isEmpty();
    }

    private boolean hasPublicComment(Ticket ticket) {
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId()).stream()
                .anyMatch(c -> c.getVisibility() == CommentVisibility.PUBLIC);
    }

    private boolean isReviewerOrAdmin(Ticket ticket, User user) {
        return isAdmin(user) || isReviewer(ticket, user);
    }

    /** Transiciones permitidas según estado actual, rol y reglas de negocio. */
    private List<TicketTransitionView> availableTransitions(Ticket ticket, User current) {
        List<TicketTransitionView> actions = new ArrayList<>();
        TicketStatus status = ticket.getStatus();
        boolean mine = isAssignee(ticket, current);
        boolean admin = isAdmin(current);
        boolean reviewer = isReviewerOrAdmin(ticket, current);
        int wipLimit = settingsService.wipLimit();

        if (status == TicketStatus.BACKLOG) {
            actions.add(new TicketTransitionView("START_ANALYSIS", "Iniciar análisis", "ANALYSIS",
                    "primary", false, null,
                    "Se te asignará el ticket y arrancará el cronómetro."));
        } else if (status == TicketStatus.ANALYSIS) {
            if (mine || admin) {
                actions.add(new TicketTransitionView("START_DEVELOPMENT", "Iniciar desarrollo", "DEVELOPMENT",
                        "primary", false, null,
                        "Cupo WIP " + countWip() + "/" + wipLimit + ". Requiere descripción o nota de causa raíz."));
                if (ticket.isBlocked()) {
                    actions.add(new TicketTransitionView("UNBLOCK", "Desbloquear", null,
                            "secondary", false, null, "Devuelve el ticket al flujo normal."));
                } else {
                    actions.add(new TicketTransitionView("BLOCK", "Marcar como bloqueado", null,
                            "warning", true, "Motivo del bloqueo",
                            "Pausa el cronómetro y libera un espacio del WIP."));
                }
            }
        } else if (status == TicketStatus.DEVELOPMENT) {
            if (mine || admin) {
                if (ticket.isBlocked()) {
                    actions.add(new TicketTransitionView("UNBLOCK", "Desbloquear", null,
                            "secondary", false, null, "Devuelve el ticket al flujo normal."));
                } else {
                    actions.add(new TicketTransitionView("SEND_TO_REVIEW", "Enviar a revisión", "REVIEW",
                            "primary", false, null,
                            "Requiere revisor distinto, nota técnica o evidencia y tiempo registrado."));
                    actions.add(new TicketTransitionView("BLOCK", "Marcar como bloqueado", null,
                            "warning", true, "Motivo del bloqueo",
                            "Pausa el cronómetro y libera un espacio del WIP."));
                }
            }
        } else if (status == TicketStatus.REVIEW) {
            if (reviewer) {
                actions.add(new TicketTransitionView("APPROVE", "Aprobar y resolver", "RESOLVED",
                        "success", false, null,
                        "Requiere DoD completo y al menos un comentario público."));
                actions.add(new TicketTransitionView("REJECT", "Devolver a desarrollo", "DEVELOPMENT",
                        "warning", true, "¿Qué falló en QA / Code review?",
                        "El comentario queda como nota interna para el responsable."));
            }
        } else if (status == TicketStatus.RESOLVED && (admin || mine || reviewer
                || isReporter(ticket, current))) {
            actions.add(new TicketTransitionView("REOPEN", "Reabrir incidente", "ANALYSIS",
                    "warning", true, "Motivo de la reapertura",
                    "Vuelve a En Análisis y reinicia el seguimiento."));
        }
        return actions;
    }

    /**
     * Ejecuta una transición explícita del flujo. El estado nunca cambia al abrir el
     * ticket ni al guardar propiedades: solo se mueve desde aquí o desde el Kanban.
     */
    @Transactional
    public Ticket transition(Long ticketId, String actionKey, String comment, User actor) {
        Ticket ticket = getTicket(ticketId);
        String action = actionKey == null ? "" : actionKey.trim().toUpperCase(Locale.ROOT);
        String note = blankToNull(comment);

        boolean allowed = availableTransitions(ticket, actor).stream()
                .anyMatch(transition -> transition.getKey().equals(action));
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Esta acción no está disponible para tu rol o para el estado actual del ticket.");
        }

        switch (action) {
            case "START_ANALYSIS" -> startAnalysis(ticket, actor);
            case "START_DEVELOPMENT" -> startDevelopment(ticket, actor);
            case "BLOCK" -> blockTicket(ticket, actor, note);
            case "UNBLOCK" -> unblockTicket(ticket, actor);
            case "SEND_TO_REVIEW" -> sendToReview(ticket, actor);
            case "REJECT" -> rejectReview(ticket, actor, note);
            case "APPROVE" -> approveReview(ticket, actor);
            case "REOPEN" -> reopenTicket(ticket, actor, note);
            default -> throw new IllegalArgumentException("Acción de flujo no válida: " + actionKey);
        }

        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);
        return ticket;
    }

    private void startAnalysis(Ticket ticket, User actor) {
        if (ticket.getStatus() != TicketStatus.BACKLOG) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Iniciar análisis solo está disponible desde Nuevo / Backlog.");
        }
        if (ticket.getPriority() == null || ticket.getType() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Define la prioridad y el tipo del ticket antes de iniciar el análisis.");
        }
        User previousAssignee = ticket.getAssignee();
        if (previousAssignee == null || (!isAssignee(ticket, actor) && !isAdmin(actor))) {
            ticket.setAssignee(actor);
            audit(ticket, actor, "tomó el ticket para análisis",
                    previousAssignee == null
                            ? "Asignado automáticamente a quien inició el análisis"
                            : previousAssignee.getName() + " → " + actor.getName());
            if (previousAssignee != null && !previousAssignee.getId().equals(actor.getId())) {
                notificationService.create(previousAssignee, actor, NotificationType.ASSIGNMENT,
                        actor.getName() + " tomó el ticket " + ticket.getCode(), "/tickets/" + ticket.getId());
            }
        }
        TicketStatus previous = ticket.getStatus();
        ticket.setStatus(TicketStatus.ANALYSIS);
        ticket.setResolvedAt(null);
        ticket.setBlocked(false);
        audit(ticket, actor, "inició el análisis", previous.getShortLabel() + " → " + ticket.getStatus().getShortLabel());
        ensureTimerStarted(ticket, actor);
        notifyStatus(ticket, actor, "inició el análisis", null);
    }

    private void startDevelopment(Ticket ticket, User actor) {
        if (ticket.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Desbloquea el ticket antes de iniciar el desarrollo.");
        }
        long wip = countWip();
        int wipLimit = settingsService.wipLimit();
        if (wip >= wipLimit) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El tablero de desarrollo está lleno (" + wip + "/" + wipLimit + "). Libera un cupo WIP antes de continuar.");
        }
        boolean described = ticket.getDescription() != null && ticket.getDescription().trim().length() >= 20;
        if (!described && !hasInternalNote(ticket)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Añade una descripción clara o una nota interna con la causa raíz antes de iniciar el desarrollo.");
        }
        TicketStatus previous = ticket.getStatus();
        ticket.setStatus(TicketStatus.DEVELOPMENT);
        ticket.setResolvedAt(null);
        audit(ticket, actor, "inició el desarrollo", previous.getShortLabel() + " → " + ticket.getStatus().getShortLabel()
                + " · WIP " + (wip + 1) + "/" + wipLimit);
        ensureTimerStarted(ticket, actor);
        if (slaUnder30Minutes(ticket)) {
            audit(ticket, actor, "alertó SLA próximo a vencer",
                    ticket.getDueAt() == null ? "Sin objetivo" : TimeUtils.dateTime(ticket.getDueAt()));
            notificationService.create(ticket.getAssignee() == null ? actor : ticket.getAssignee(), actor,
                    NotificationType.SLA, ticket.getCode() + " vence en menos de 30 minutos", "/tickets/" + ticket.getId());
        }
        notifyStatus(ticket, actor, "inició el desarrollo", null);
    }

    private void blockTicket(Ticket ticket, User actor, String reason) {
        if (reason == null) {
            throw new IllegalArgumentException("Escribe el motivo del bloqueo antes de bloquear el ticket.");
        }
        ticket.setBlocked(true);
        ensureTimerStopped(ticket, actor);
        recordInternalNote(ticket, actor, "Motivo del bloqueo: " + reason);
        audit(ticket, actor, "bloqueó el ticket", reason);
        notifyStatus(ticket, actor, "quedó bloqueado", null);
    }

    private void unblockTicket(Ticket ticket, User actor) {
        ticket.setBlocked(false);
        audit(ticket, actor, "desbloqueó el ticket", "Vuelve al flujo normal");
        notifyStatus(ticket, actor, "quedó desbloqueado", null);
    }

    private void sendToReview(Ticket ticket, User actor) {
        if (!isAssignee(ticket, actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el responsable asignado puede enviar este ticket a revisión.");
        }
        if (ticket.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Desbloquea el ticket antes de enviarlo a revisión.");
        }
        User reviewer = ticket.getReviewer();
        if (reviewer == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Asigna un revisor (QA / Code review) antes de enviar el ticket.");
        }
        if (ticket.getAssignee() != null && reviewer.getId().equals(ticket.getAssignee().getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El revisor debe ser una persona distinta al desarrollador asignado.");
        }
        if (!hasInternalNote(ticket)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Añade al menos una nota técnica interna o evidencia (log, captura o PR) antes de enviar a revisión.");
        }
        if (!hasTrackedTime(ticket)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Registra tiempo de trabajo antes de enviar el ticket a revisión.");
        }
        ensureTimerStopped(ticket, actor);
        TicketStatus previous = ticket.getStatus();
        ticket.setStatus(TicketStatus.REVIEW);
        ticket.setResolvedAt(null);
        audit(ticket, actor, "envió a revisión", previous.getShortLabel() + " → " + ticket.getStatus().getShortLabel());
        notificationService.create(reviewer, actor, NotificationType.STATUS,
                ticket.getCode() + " está listo para tu revisión", "/tickets/" + ticket.getId());
        notifyStatus(ticket, actor, "envió a revisión", reviewer.getId());
    }

    private void rejectReview(Ticket ticket, User actor, String reason) {
        if (reason == null) {
            throw new IllegalArgumentException("Explica qué falló en QA / Code review antes de devolver el ticket.");
        }
        recordInternalNote(ticket, actor, "Devolución a desarrollo: " + reason);
        ticket.setDodTested(false);
        ticket.setDodReviewed(false);

        boolean wipFull = countWip() >= settingsService.wipLimit();
        if (wipFull) {
            addTag(ticket, "Retorno QA", actor);
            if (ticket.getPriority() != Priority.HIGH) {
                Priority previous = ticket.getPriority();
                ticket.setPriority(Priority.HIGH);
                ticket.setDueAt(ticket.getCreatedAt().plusHours(settingsService.slaHours(Priority.HIGH)));
                audit(ticket, actor, "elevó la prioridad a Alta", previous.getLabel() + " → " + Priority.HIGH.getLabel());
            }
        }
        TicketStatus previous = ticket.getStatus();
        ticket.setStatus(TicketStatus.DEVELOPMENT);
        ticket.setResolvedAt(null);
        ticket.setBlocked(false);
        audit(ticket, actor, "devolvió a desarrollo", previous.getShortLabel() + " → " + ticket.getStatus().getShortLabel()
                + (wipFull ? " · WIP lleno: etiqueta Retorno QA y prioridad alta" : ""));
        User assignee = ticket.getAssignee();
        if (assignee != null && !assignee.getId().equals(actor.getId())) {
            notificationService.create(assignee, actor, NotificationType.STATUS,
                    ticket.getCode() + " volvió a desarrollo: " + reason, "/tickets/" + ticket.getId());
        }
    }

    private void approveReview(Ticket ticket, User actor) {
        assertDefinitionOfDone(ticket);
        if (!hasPublicComment(ticket)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Publica al menos un comentario para el cliente antes de resolver el ticket.");
        }
        ensureTimerStopped(ticket, actor);
        TicketStatus previous = ticket.getStatus();
        ticket.setStatus(TicketStatus.RESOLVED);
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setBlocked(false);
        ticket.setTimeTrackingStartAt(null);
        ticket.setTimeTrackingBy(null);
        ticket.setTimeTrackingEndAt(ticket.getResolvedAt());
        audit(ticket, actor, "aprobó y resolvió el ticket", previous.getShortLabel() + " → Resuelto · SLA congelado");
        closeDuplicateChildren(ticket, actor);
        notifyStatus(ticket, actor, "resolvió el ticket", null);
    }

    private void reopenTicket(Ticket ticket, User actor, String reason) {
        if (reason == null) {
            throw new IllegalArgumentException("Escribe el motivo de la reapertura antes de reabrir el incidente.");
        }
        recordInternalNote(ticket, actor, "Reapertura del incidente: " + reason);
        TicketStatus previous = ticket.getStatus();
        ticket.setStatus(TicketStatus.ANALYSIS);
        ticket.setResolvedAt(null);
        ticket.setBlocked(false);
        ticket.setDodTested(false);
        ticket.setDodReviewed(false);
        ticket.setDodDocumented(hasPublicComment(ticket));
        audit(ticket, actor, "reabrió el incidente", previous.getShortLabel() + " → " + ticket.getStatus().getShortLabel()
                + " · " + reason);
        if (isAssignee(ticket, actor) || isAdmin(actor)) {
            try {
                ensureTimerStarted(ticket, actor);
            } catch (ResponseStatusException ex) {
                audit(ticket, actor, "reanudó el seguimiento sin cronómetro", ex.getReason());
            }
        }
        User assignee = ticket.getAssignee();
        if (assignee != null && !assignee.getId().equals(actor.getId())) {
            notificationService.create(assignee, actor, NotificationType.STATUS,
                    ticket.getCode() + " fue reabierto: " + reason, "/tickets/" + ticket.getId());
        }
    }

    private boolean slaUnder30Minutes(Ticket ticket) {
        if (ticket.getDueAt() == null || !ticket.getStatus().isActive()) {
            return false;
        }
        return Duration.between(LocalDateTime.now(), ticket.getDueAt()).toMinutes() < 30;
    }

    private boolean hasTrackedTime(Ticket ticket) {
        if (ticket.getTotalSpentSeconds() > 0) {
            return true;
        }
        return ticket.getTimeTrackingStartAt() != null
                && Duration.between(ticket.getTimeTrackingStartAt(), LocalDateTime.now()).getSeconds() > 0;
    }

    private void addTag(Ticket ticket, String name, User actor) {
        String normalized = name.trim();
        boolean exists = ticket.getTags().stream()
                .anyMatch(tag -> tag.getName().equalsIgnoreCase(normalized));
        if (exists) {
            return;
        }
        Tag tag = tagRepository.findByNameIgnoreCase(normalized)
                .orElseGet(() -> tagRepository.save(new Tag(normalized, colorFor(normalized))));
        ticket.getTags().add(tag);
        audit(ticket, actor, "añadió la etiqueta " + tag.getName(), "Regla automática del flujo");
    }

    private void recordInternalNote(Ticket ticket, User actor, String body) {
        TicketComment comment = new TicketComment();
        comment.setTicket(ticket);
        comment.setAuthor(actor);
        comment.setBody(body);
        comment.setVisibility(CommentVisibility.INTERNAL);
        commentRepository.save(comment);
    }

    private void notifyStatus(Ticket ticket, User actor, String message, Long excludedUserId) {
        Set<Long> notified = new HashSet<>();
        if (excludedUserId != null) {
            notified.add(excludedUserId);
        }
        notified.add(actor.getId());
        User assignee = ticket.getAssignee();
        if (assignee != null && !notified.contains(assignee.getId())) {
            notificationService.create(assignee, actor, NotificationType.STATUS,
                    ticket.getCode() + " " + message, "/tickets/" + ticket.getId());
            notified.add(assignee.getId());
        }
        User reporter = ticket.getReporter();
        if (reporter != null && !notified.contains(reporter.getId())) {
            notificationService.create(reporter, actor, NotificationType.STATUS,
                    ticket.getCode() + " " + message, "/tickets/" + ticket.getId());
        }
    }

    /** Arranca el cronómetro respetando la regla de una sola sesión activa por usuario. */
    private void ensureTimerStarted(Ticket ticket, User actor) {
        if (ticket.getTimeTrackingStartAt() != null) {
            return;
        }
        if (ticket.getAssignee() != null && !isAssignee(ticket, actor) && !isAdmin(actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el responsable asignado o un administrador puede iniciar el cronómetro.");
        }
        if (ticketRepository.countByTimeTrackingByIdAndTimeTrackingStartAtIsNotNull(actor.getId()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya tienes un cronómetro en marcha. Detén el ticket actual antes de iniciar otro.");
        }
        LocalDateTime now = LocalDateTime.now();
        ticket.setTimeTrackingStartAt(now);
        ticket.setTimeTrackingBy(actor);
        ticket.setUpdatedAt(now);
        audit(ticket, actor, "inició el cronómetro", "Seguimiento iniciado por la transición de flujo");
    }

    /** Pausa el cronómetro y acumula los minutos de la sesión en curso. */
    private void ensureTimerStopped(Ticket ticket, User actor) {
        LocalDateTime started = ticket.getTimeTrackingStartAt();
        if (started == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        long seconds = TimeUtils.secondsBetween(started, now);
        ticket.addTrackedSeconds(seconds);
        ticket.setTimeTrackingEndAt(now);
        ticket.setTimeTrackingStartAt(null);
        ticket.setTimeTrackingBy(null);
        audit(ticket, actor, "pausó el cronómetro",
                "Se registraron " + TimeUtils.preciseDurationLabel(seconds) + " de trabajo");
    }

    /**
     * Inicia el cronómetro de un ticket.
     * Si el ticket tiene asignatario, solo él puede iniciarlo; si no lo tiene, cualquier usuario puede hacerlo.
     * Solo puede haber una sesión activa a la vez.
     */
    @Transactional
    public Ticket startTimer(Long ticketId, User actor) {
        Ticket ticket = getTicket(ticketId);
        if (!ticket.getStatus().isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede iniciar el cronómetro de un ticket resuelto.");
        }
        if (ticket.getTimeTrackingStartAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El cronómetro ya está en marcha. Solo quien lo inició puede detenerlo.");
        }
        if (ticket.getAssignee() != null && !ticket.getAssignee().getId().equals(actor.getId())
                && !isAdmin(actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el usuario asignado o un administrador puede iniciar el cronómetro de este ticket.");
        }
        // Un usuario no puede tener dos cronómetros en marcha: el mini-reproductor
        // solo muestra uno y el tiempo quedaría descuadrado.
        if (ticketRepository.countByTimeTrackingByIdAndTimeTrackingStartAtIsNotNull(actor.getId()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya tienes un cronómetro en marcha. Detén el ticket actual antes de iniciar otro.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (ticket.getAssignee() == null) {
            // Tomar un ticket sin asignar al empezar a trabajar evita que otro
            // usuario lo inicie en paralelo y mantiene el tiempo en un solo dueño.
            ticket.setAssignee(actor);
            audit(ticket, actor, "tomó el ticket", "Asignado automáticamente al iniciar el cronómetro");
        }
        ticket.setTimeTrackingStartAt(now);
        ticket.setTimeTrackingBy(actor);
        ticket.setUpdatedAt(now);
        ticketRepository.save(ticket);
        audit(ticket, actor, "inició el cronómetro", "Seguimiento de tiempo iniciado");
        return ticket;
    }

    /**
     * Detiene el cronómetro y suma los minutos de la sesión al tiempo invertido acumulado.
     * Únicamente puede detenerlo el usuario que lo inició.
     */
    @Transactional
    public Ticket stopTimer(Long ticketId, User actor) {
        Ticket ticket = getTicket(ticketId);
        LocalDateTime started = ticket.getTimeTrackingStartAt();
        if (started == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cronómetro no está en marcha.");
        }
        User trackingBy = ticket.getTimeTrackingBy();
        if (trackingBy != null) {
            if (!trackingBy.getId().equals(actor.getId()) && !isAdmin(actor)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Solo " + trackingBy.getName() + " o un administrador pueden detener el cronómetro.");
            }
        } else if (ticket.getAssignee() != null && !ticket.getAssignee().getId().equals(actor.getId())
                && !isAdmin(actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el usuario asignado puede detener el cronómetro de este ticket.");
        }
        LocalDateTime now = LocalDateTime.now();
        long seconds = TimeUtils.secondsBetween(started, now);
        ticket.addTrackedSeconds(seconds);
        ticket.setTimeTrackingEndAt(now);
        ticket.setTimeTrackingStartAt(null);
        ticket.setTimeTrackingBy(null);
        ticket.setUpdatedAt(now);
        ticketRepository.save(ticket);
        audit(ticket, actor, "detuvo el cronómetro",
                "Se registraron " + TimeUtils.preciseDurationLabel(seconds) + " de trabajo");
        return ticket;
    }

    @Transactional(readOnly = true)
    public List<KanbanColumnView> kanban(List<TicketCardView> cards) {
        List<KanbanColumnView> columns = new ArrayList<>();
        for (TicketStatus status : TicketStatus.values()) {
            KanbanColumnView column = new KanbanColumnView();
            column.setStatusKey(status.getKey());
            column.setLabel(status.getLabel());
            column.setBadgeLabel(status.getShortLabel());
            List<TicketCardView> matching = cards.stream()
                    .filter(card -> status.getKey().equals(card.getStatusKey()))
                    .toList();
            column.setTickets(matching);
            column.setCount(matching.size());
            columns.add(column);
        }
        return columns;
    }

    @Transactional(readOnly = true)
    public long countOpen() {
        return ticketRepository.countByStatusNot(TicketStatus.RESOLVED);
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return ticketRepository.count();
    }

    @Transactional(readOnly = true)
    public long countResolved() {
        return ticketRepository.countByStatus(TicketStatus.RESOLVED);
    }

    @Transactional(readOnly = true)
    public long countMine() {
        return ticketRepository.countByAssigneeIdAndStatusNot(userService.currentUser().getId(), TicketStatus.RESOLVED);
    }

    @Transactional(readOnly = true)
    public long countCreatedByMe() {
        return ticketRepository.countByReporterId(userService.currentUser().getId());
    }

    @Transactional(readOnly = true)
    public long countUnassigned() {
        return ticketRepository.countByAssigneeIsNullAndStatusNot(TicketStatus.RESOLVED);
    }

    @Transactional(readOnly = true)
    public long countCritical() {
        return ticketRepository.countByPriorityAndStatusNot(Priority.CRITICAL, TicketStatus.RESOLVED);
    }

    @Transactional(readOnly = true)
    public long countUrgent() {
        return ticketRepository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(ticket -> ticket.getStatus().isActive()
                        && (ticket.getPriority() == Priority.CRITICAL || ticket.getPriority() == Priority.HIGH))
                .count();
    }

    @Transactional(readOnly = true)
    public long countBlocked() {
        return ticketRepository.countByBlockedTrueAndStatusNot(TicketStatus.RESOLVED);
    }

    @Transactional(readOnly = true)
    public long countDueSoon() {
        LocalDateTime now = LocalDateTime.now();
        return ticketRepository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(ticket -> ticket.getStatus().isActive() && ticket.getDueAt() != null
                        && ticket.getDueAt().isAfter(now) && ticket.getDueAt().isBefore(now.plusHours(24)))
                .count();
    }

    @Transactional(readOnly = true)
    public long countBreached() {
        LocalDateTime now = LocalDateTime.now();
        return ticketRepository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(ticket -> ticket.getStatus().isActive() && ticket.getDueAt() != null
                        && ticket.getDueAt().isBefore(now))
                .count();
    }

    @Transactional(readOnly = true)
    public long countReview() {
        return ticketRepository.countByStatus(TicketStatus.REVIEW);
    }

    @Transactional(readOnly = true)
    public long countResolvedToday() {
        return ticketRepository.countByResolvedAtBetween(
                LocalDate.now().atStartOfDay(), LocalDate.now().atTime(23, 59, 59));
    }

    @Transactional(readOnly = true)
    public long countCreatedToday() {
        return ticketRepository.countByCreatedAtBetween(
                LocalDate.now().atStartOfDay(), LocalDate.now().atTime(23, 59, 59));
    }

    @Transactional(readOnly = true)
    public long countResolvedBetween(LocalDateTime from, LocalDateTime to) {
        return ticketRepository.countByResolvedAtBetween(from, to);
    }

    @Transactional(readOnly = true)
    public List<AuditEntry> latestAudit(int limit) {
        return auditRepository.findTop12ByOrderByCreatedAtDesc().stream().limit(limit).toList();
    }

    @Transactional(readOnly = true)
    public List<Ticket> findByAssigneeAndActive(Long userId) {
        return ticketRepository.findByAssigneeIdOrderByUpdatedAtDesc(userId).stream()
                .filter(ticket -> ticket.getStatus().isActive())
                .toList();
    }

    @Transactional
    public Ticket create(TicketForm form, User reporter) {
        Project project = projectRepository.findById(form.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un proyecto válido"));
        // Si no se eligió responsable, el ticket queda asignado a quien lo abre.
        // Así siempre existe un único responsable con permisos de edición.
        User assignee = form.getAssigneeId() == null || form.getAssigneeId() == 0L
                ? reporter
                : userRepository.findById(form.getAssigneeId()).orElse(reporter);
        Ticket ticket = new Ticket();
        ticket.setCode(nextCode());
        ticket.setTitle(form.getTitle().trim());
        ticket.setDescription(form.getDescription().trim());
        ticket.setReproductionSteps(blankToNull(form.getReproductionSteps()));
        ticket.setType(form.getType());
        ticket.setPriority(form.getPriority());
        ticket.setStatus(form.getStatus() == null ? TicketStatus.BACKLOG : form.getStatus());
        ticket.setProject(project);
        ticket.setReporter(reporter);
        ticket.setAssignee(assignee);
        ticket.setClient(blankToNull(form.getClient()));
        ticket.setRepositoryUrl(normalizeRepositoryUrl(form.getRepositoryUrl()));
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        // La fecha fin se calcula desde el formulario (SLA por prioridad), pero el usuario puede ajustarla.
        ticket.setDueAt(form.getDueAt() != null
                ? form.getDueAt()
                : LocalDateTime.now().plusHours(settingsService.slaHours(form.getPriority())));
        ticket.setTags(resolveTags(form.getTags()));
        ticket.setTimeSpentMinutes(0);
        ticket.setTimeSpentSeconds(0);
        ticket.setPublicToken(newPublicToken());
        if (ticket.getStatus() == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(LocalDateTime.now());
        }
        ticketRepository.save(ticket);

        if (form.getAttachments() != null) {
            for (MultipartFile file : form.getAttachments()) {
                if (file == null || file.isEmpty()) {
                    continue;
                }
                try {
                    FileStorageService.StoredFile stored = fileStorageService.store(file);
                    TicketAttachment attachment = new TicketAttachment();
                    attachment.setTicket(ticket);
                    attachment.setOriginalName(stored.originalName());
                    attachment.setStoredName(stored.storedName());
                    attachment.setContentType(stored.contentType());
                    attachment.setSizeBytes(stored.size());
                    attachmentRepository.save(attachment);
                } catch (IOException ignored) {
                    // Un archivo que falla no debe impedir la creación del ticket.
                }
            }
        }

        audit(ticket, reporter, "creó el ticket", ticket.getCode());
        if (assignee != null && !assignee.getId().equals(reporter.getId())) {
            notificationService.create(assignee, reporter, NotificationType.ASSIGNMENT,
                    reporter.getName() + " te asignó el ticket " + ticket.getCode(),
                    "/tickets/" + ticket.getId());
        }
        return ticket;
    }

    @Transactional
    public void addComment(Long ticketId, CommentForm form, User author) {
        Ticket ticket = getTicket(ticketId);
        CommentVisibility visibility = form.getVisibility() == null
                ? CommentVisibility.PUBLIC : form.getVisibility();
        if (visibility == CommentVisibility.INTERNAL) {
            assertCanSeeInternal(ticket, author);
        }
        TicketComment comment = new TicketComment();
        comment.setTicket(ticket);
        comment.setAuthor(author);
        comment.setBody(form.getBody().trim());
        comment.setVisibility(visibility);
        commentRepository.save(comment);
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);

        boolean internal = comment.getVisibility() == CommentVisibility.INTERNAL;
        audit(ticket, author, internal ? "añadió una nota técnica interna" : "comentó en el ticket",
                internal ? "Nota interna" : "Comentario público");

        Set<Long> notified = new HashSet<>();
        if (ticket.getAssignee() != null && !ticket.getAssignee().getId().equals(author.getId())) {
            notificationService.create(ticket.getAssignee(), author, NotificationType.COMMENT,
                    author.getName() + " comentó en " + ticket.getCode(), "/tickets/" + ticket.getId());
            notified.add(ticket.getAssignee().getId());
        }
        if (ticket.getReviewer() != null && !ticket.getReviewer().getId().equals(author.getId())
                && !notified.contains(ticket.getReviewer().getId())) {
            notificationService.create(ticket.getReviewer(), author, NotificationType.COMMENT,
                    author.getName() + " comentó en " + ticket.getCode(), "/tickets/" + ticket.getId());
            notified.add(ticket.getReviewer().getId());
        }
        String body = form.getBody().toLowerCase(Locale.ROOT);
        for (User user : userRepository.findByActiveTrueOrderByIdAsc()) {
            if (user.getId().equals(author.getId()) || notified.contains(user.getId())) {
                continue;
            }
            String firstName = user.getName().split("\\s+")[0].toLowerCase(Locale.ROOT);
            if (body.contains("@" + user.getDisplayName().toLowerCase(Locale.ROOT))
                    || body.contains("@" + firstName)) {
                notificationService.create(user, author, NotificationType.MENTION,
                        author.getName() + " te mencionó en " + ticket.getCode(), "/tickets/" + ticket.getId());
                notified.add(user.getId());
            }
        }
    }

    @Transactional
    public Ticket updateStatus(Long ticketId, TicketStatus status, User actor) {
        return updateStatus(ticketId, status, null, actor);
    }

    /** El arrastre en Kanban usa las mismas validaciones que los botones de flujo. */
    @Transactional
    public Ticket updateStatus(Long ticketId, TicketStatus status, String comment, User actor) {
        Ticket ticket = getTicket(ticketId);
        if (status == null || ticket.getStatus() == status) {
            return ticket;
        }
        String action = actionForStatus(ticket.getStatus(), status);
        if (action == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ese movimiento no es válido en el flujo. Usa los botones del ticket.");
        }
        return transition(ticketId, action, comment, actor);
    }

    private String actionForStatus(TicketStatus from, TicketStatus to) {
        if (from == TicketStatus.BACKLOG && to == TicketStatus.ANALYSIS) {
            return "START_ANALYSIS";
        }
        if (from == TicketStatus.ANALYSIS && to == TicketStatus.DEVELOPMENT) {
            return "START_DEVELOPMENT";
        }
        if (from == TicketStatus.DEVELOPMENT && to == TicketStatus.REVIEW) {
            return "SEND_TO_REVIEW";
        }
        if (from == TicketStatus.REVIEW && to == TicketStatus.RESOLVED) {
            return "APPROVE";
        }
        if (from == TicketStatus.REVIEW && to == TicketStatus.DEVELOPMENT) {
            return "REJECT";
        }
        if (from == TicketStatus.RESOLVED && to == TicketStatus.ANALYSIS) {
            return "REOPEN";
        }
        return null;
    }

    @Transactional
    public void updateProperties(Long ticketId, PropertyForm form, User actor) {
        Ticket ticket = getTicket(ticketId);
        assertCanReview(ticket, actor);
        if (!ticket.getStatus().isActive() && !isAdmin(actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Ticket resuelto: las propiedades críticas están bloqueadas. Reabrí el incidente para editarlas.");
        }
        boolean changed = false;

        if (form.getPriority() != null && form.getPriority() != ticket.getPriority()) {
            assertCanEdit(ticket, actor);
            Priority previous = ticket.getPriority();
            ticket.setPriority(form.getPriority());
            if (ticket.getStatus().isActive()) {
                ticket.setDueAt(ticket.getCreatedAt().plusHours(settingsService.slaHours(form.getPriority())));
            }
            audit(ticket, actor, "cambió la prioridad a " + form.getPriority().getLabel(),
                    previous.getLabel() + " → " + form.getPriority().getLabel());
            changed = true;
        }

        Long previousAssigneeId = ticket.getAssignee() == null ? null : ticket.getAssignee().getId();
        if (!Objects.equals(previousAssigneeId, form.getAssigneeId())) {
            assertCanEdit(ticket, actor);
            User newAssignee = form.getAssigneeId() == null ? null
                    : userRepository.findById(form.getAssigneeId())
                            .orElseThrow(() -> new IllegalArgumentException("El responsable seleccionado no existe."));
            ticket.setAssignee(newAssignee);
            audit(ticket, actor,
                    newAssignee == null ? "quitó el asignatario" : "asignó el ticket a " + newAssignee.getName(),
                    newAssignee == null ? "Sin asignar" : newAssignee.getName());
            if (newAssignee != null) {
                notificationService.create(newAssignee, actor, NotificationType.ASSIGNMENT,
                        actor.getName() + " te asignó el ticket " + ticket.getCode(), "/tickets/" + ticket.getId());
            }
            changed = true;
        }

        Long previousReviewerId = ticket.getReviewer() == null ? null : ticket.getReviewer().getId();
        if (!Objects.equals(previousReviewerId, form.getReviewerId())) {
            assertCanEdit(ticket, actor);
            User newReviewer = form.getReviewerId() == null ? null
                    : userRepository.findById(form.getReviewerId())
                            .orElseThrow(() -> new IllegalArgumentException("El revisor seleccionado no existe."));
            ticket.setReviewer(newReviewer);
            audit(ticket, actor,
                    newReviewer == null ? "quitó el revisor" : "asignó la revisión a " + newReviewer.getName(),
                    newReviewer == null ? "Sin revisor" : newReviewer.getName());
            changed = true;
        }

        if (form.getTags() != null) {
            Set<Tag> newTags = resolveTags(form.getTags());
            if (!tagNames(ticket.getTags()).equals(tagNames(newTags))) {
                assertCanEdit(ticket, actor);
                ticket.setTags(newTags);
                audit(ticket, actor, "actualizó las etiquetas",
                        newTags.isEmpty() ? "Sin etiquetas" : tagNames(newTags));
                changed = true;
            }
        }
        if (changed) {
            ticket.setUpdatedAt(LocalDateTime.now());
            ticketRepository.save(ticket);
        }
    }

    /* ------------------------------------------------------------------ *
     * Checklist de cierre, duplicados, acciones en lote y vista pública.
     * ------------------------------------------------------------------ */

    @Transactional
    public void updateDefinitionOfDone(Long ticketId, DefinitionOfDoneForm form, User actor) {
        Ticket ticket = getTicket(ticketId);
        assertCanReview(ticket, actor);
        if (!ticket.getStatus().isActive() && !isAdmin(actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Ticket resuelto: el checklist de cierre está congelado.");
        }
        if (hasPublicComment(ticket)) {
            form.setDodDocumented(true);
        }
        boolean changed = false;
        if (ticket.isDodTested() != form.isDodTested()) {
            ticket.setDodTested(form.isDodTested());
            changed = true;
        }
        if (ticket.isDodReviewed() != form.isDodReviewed()) {
            if (!isReviewerOrAdmin(ticket, actor)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Solo el revisor asignado o un administrador puede marcar la aprobación de código.");
            }
            ticket.setDodReviewed(form.isDodReviewed());
            changed = true;
        }
        if (ticket.isDodDocumented() != form.isDodDocumented()) {
            ticket.setDodDocumented(form.isDodDocumented());
            changed = true;
        }
        if (changed) {
            ticket.setUpdatedAt(LocalDateTime.now());
            ticketRepository.save(ticket);
            audit(ticket, actor, "actualizó el checklist de cierre",
                    form.isComplete() ? "DoD completado" : "DoD pendiente");
        }
    }

    @Transactional
    public void mergeDuplicate(Long parentId, String childCode, String impactSummary, User actor) {
        Ticket parent = getTicket(parentId);
        assertCanEdit(parent, actor);
        if (childCode == null || childCode.isBlank()) {
            throw new IllegalArgumentException("Indica el código del reporte duplicado.");
        }
        Ticket child = ticketRepository.findByCodeIgnoreCase(childCode.trim())
                .orElseThrow(() -> new IllegalArgumentException("No existe un ticket con ese código."));
        assertCanEdit(child, actor);
        if (child.getId().equals(parent.getId())) {
            throw new IllegalArgumentException("Un ticket no puede agruparse a sí mismo.");
        }
        if (parent.getParentTicket() != null && parent.getParentTicket().getId().equals(child.getId())) {
            throw new IllegalArgumentException("No se puede crear un ciclo entre tickets duplicados.");
        }
        if (child.getParentTicket() != null && child.getParentTicket().getId().equals(parent.getId())) {
            return;
        }
        child.setParentTicket(parent);
        child.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(child);
        parent.setDuplicateCount(parent.getDuplicateCount() + 1);
        if (impactSummary != null && !impactSummary.isBlank()) {
            parent.setImpactSummary(impactSummary.trim());
        }
        parent.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(parent);
        audit(parent, actor, "agrupó un reporte duplicado", child.getCode());
        audit(child, actor, "se agrupó bajo " + parent.getCode(), "Duplicado de " + parent.getCode());
    }

    /** Reasigna y/o etiqueta varios tickets desde la lista o el Kanban. */
    @Transactional
    public int bulkUpdate(BulkActionForm form, User actor) {
        if (form == null || form.getIds() == null || form.getIds().isEmpty()) {
            return 0;
        }
        User assignee = null;
        boolean unassign = false;
        if (form.getAssigneeId() != null) {
            unassign = form.getAssigneeId() == 0L;
            if (!unassign) {
                assignee = userRepository.findById(form.getAssigneeId()).orElse(null);
                if (assignee == null) {
                    throw new IllegalArgumentException("El responsable seleccionado no existe.");
                }
            }
        }
        boolean changeTags = form.getTags() != null;
        int updated = 0;
        for (Long id : form.getIds()) {
            Ticket ticket = ticketRepository.findById(id).orElse(null);
            if (ticket == null || !canEdit(ticket, actor)) {
                // No se tocan tickets ajenos: el lote solo afecta lo que el usuario puede gestionar.
                continue;
            }
            boolean changed = false;
            if (form.getAssigneeId() != null) {
                Long previousId = ticket.getAssignee() == null ? null : ticket.getAssignee().getId();
                Long nextId = assignee == null ? null : assignee.getId();
                if (!Objects.equals(previousId, nextId)) {
                    ticket.setAssignee(assignee);
                    audit(ticket, actor, unassign ? "quitó el asignatario" : "reasignó el ticket en lote",
                            assignee == null ? "Sin asignar" : assignee.getName());
                    changed = true;
                }
            }
            if (changeTags) {
                Set<Tag> newTags = resolveTags(form.getTags());
                if (!tagNames(ticket.getTags()).equals(tagNames(newTags))) {
                    ticket.setTags(newTags);
                    audit(ticket, actor, "actualizó las etiquetas en lote",
                            newTags.isEmpty() ? "Sin etiquetas" : tagNames(newTags));
                    changed = true;
                }
            }
            if (changed) {
                ticket.setUpdatedAt(LocalDateTime.now());
                ticketRepository.save(ticket);
                updated++;
            }
        }
        return updated;
    }

    /** Datos ligeros para el drawer de vista previa. */
    @Transactional
    public TicketDetailView preview(Long id) {
        return detail(id);
    }

    @Transactional(readOnly = true)
    public ActiveTimerView activeTimerForCurrentUser() {
        User current = userService.currentUser();
        return ticketRepository
                .findTopByTimeTrackingByIdAndTimeTrackingStartAtIsNotNullOrderByTimeTrackingStartAtDesc(current.getId())
                .map(ticket -> {
                    ActiveTimerView view = new ActiveTimerView();
                    view.setId(ticket.getId());
                    view.setCode(ticket.getCode());
                    view.setTitle(ticket.getTitle());
                    view.setProjectName(ticket.getProject() == null ? null : ticket.getProject().getName());
                    view.setSpentMinutes(ticket.getTimeSpentMinutes());
                    view.setSpentSeconds((int) ticket.getTotalSpentSeconds());
                    view.setStartMillis(ticket.getTimeTrackingStartAt() == null ? 0
                            : ticket.getTimeTrackingStartAt().atZone(java.time.ZoneId.systemDefault())
                                    .toInstant().toEpochMilli());
                    return view;
                })
                .orElse(null);
    }

    /** Vista pública: solo datos del ticket y comentarios visibles al cliente. */
    @Transactional(readOnly = true)
    public TicketDetailView publicDetail(String token) {
        Ticket ticket = ticketRepository.findByPublicTokenIgnoreCase(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enlace no válido"));
        List<TicketComment> publicComments = commentRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId())
                .stream()
                .filter(comment -> comment.getVisibility() == CommentVisibility.PUBLIC)
                .toList();
        return ticketMapper.toDetail(ticket, publicComments, List.of(), List.of());
    }

    private void ensurePublicToken(Ticket ticket) {
        if (ticket.getPublicToken() == null || ticket.getPublicToken().isBlank()) {
            ticket.setPublicToken(newPublicToken());
            ticketRepository.save(ticket);
        }
    }

    private String newPublicToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private void assertDefinitionOfDone(Ticket ticket) {
        if (!ticket.isDodTested() || !ticket.isDodReviewed() || !ticket.isDodDocumented()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Completa el checklist de cierre (DoD) antes de marcar el ticket como resuelto.");
        }
    }

    /** Al resolver el padre se cierran los duplicados y se copia su comentario público. */
    private void closeDuplicateChildren(Ticket parent, User actor) {
        String publicComment = commentRepository.findByTicketIdOrderByCreatedAtAsc(parent.getId()).stream()
                .filter(comment -> comment.getVisibility() == CommentVisibility.PUBLIC)
                .reduce((first, second) -> second)
                .map(TicketComment::getBody)
                .orElse(null);
        for (Ticket child : ticketRepository.findByParentTicketIdOrderByIdAsc(parent.getId())) {
            if (child.getStatus() == TicketStatus.RESOLVED) {
                continue;
            }
            child.setStatus(TicketStatus.RESOLVED);
            child.setResolvedAt(LocalDateTime.now());
            child.setUpdatedAt(LocalDateTime.now());
            if (child.getTimeTrackingStartAt() != null) {
                child.setTimeTrackingStartAt(null);
                child.setTimeTrackingBy(null);
            }
            ticketRepository.save(child);
            audit(child, actor, "cerrado al resolver " + parent.getCode(), "Duplicado agrupado");
            if (publicComment != null) {
                TicketComment copy = new TicketComment();
                copy.setTicket(child);
                copy.setAuthor(actor);
                copy.setBody(publicComment);
                copy.setVisibility(CommentVisibility.PUBLIC);
                commentRepository.save(copy);
                audit(child, actor, "comentario público sincronizado desde " + parent.getCode(),
                        "Cierre de duplicado");
            }
        }
    }

    /** Méritos del desarrollador: tickets que resolvió, ordenados por fecha de resolución. */
    @Transactional(readOnly = true)
    public List<MeritView> meritsByUser(Long userId) {
        return ticketRepository
                .findByAssigneeIdAndStatusAndResolvedAtIsNotNullOrderByResolvedAtDesc(userId, TicketStatus.RESOLVED)
                .stream()
                .map(ticket -> {
                    MeritView view = new MeritView();
                    view.setId(ticket.getId());
                    view.setCode(ticket.getCode());
                    view.setTitle(ticket.getTitle());
                    view.setProjectName(ticket.getProject() == null ? null : ticket.getProject().getName());
                    view.setPriorityLabel(ticket.getPriority().getLabel());
                    view.setPriorityKey(ticket.getPriority().getKey());
                    view.setResolvedLabel(TimeUtils.dateTime(ticket.getResolvedAt()));
                    view.setTimeLabel(TimeUtils.preciseDurationLabel(ticket.getTotalSpentSeconds()));
                    return view;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public String code(Long ticketId) {
        return getTicket(ticketId).getCode();
    }

    private Ticket getTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket no encontrado"));
    }

    private void audit(Ticket ticket, User actor, String action, String detail) {
        AuditEntry entry = new AuditEntry();
        entry.setTicket(ticket);
        entry.setActor(actor);
        entry.setAction(action);
        entry.setDetail(detail);
        auditRepository.save(entry);
    }

    private String nextCode() {
        return ticketRepository.findTopByOrderByIdDesc()
                .map(ticket -> {
                    String code = ticket.getCode();
                    int dash = code.lastIndexOf('-');
                    int number = 100;
                    if (dash >= 0) {
                        try {
                            number = Integer.parseInt(code.substring(dash + 1));
                        } catch (NumberFormatException ignored) {
                            number = (int) ticketRepository.count() + 100;
                        }
                    }
                    return "INC-" + (number + 1);
                })
                .orElse("INC-101");
    }

    private Set<Tag> resolveTags(String raw) {
        Set<Tag> tags = new LinkedHashSet<>();
        if (raw == null || raw.isBlank()) {
            return tags;
        }
        Set<String> names = new LinkedHashSet<>();
        for (String part : raw.split("[,\\s]+")) {
            String name = part.trim().replaceFirst("^#", "").toLowerCase(Locale.ROOT);
            if (!name.isEmpty() && name.length() <= 30) {
                names.add(name);
            }
        }
        for (String name : names) {
            Tag tag = tagRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> tagRepository.save(new Tag(name, colorFor(name))));
            tags.add(tag);
        }
        return tags;
    }

    private String colorFor(String name) {
        return TAG_COLORS[Math.floorMod(name.hashCode(), TAG_COLORS.length)];
    }

    private String tagNames(Set<Tag> tags) {
        return tags.stream().map(Tag::getName).sorted().collect(Collectors.joining(", "));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Normaliza la URL del repositorio para que siempre se pueda abrir en otra pestaña. */
    private String normalizeRepositoryUrl(String value) {
        String url = blankToNull(value);
        if (url == null) {
            return null;
        }
        if (url.startsWith("git@") || url.contains("://")) {
            return url.length() > 255 ? url.substring(0, 255) : url;
        }
        url = "https://" + url;
        return url.length() > 255 ? url.substring(0, 255) : url;
    }
}
