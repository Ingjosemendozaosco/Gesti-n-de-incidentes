package com.example.demo.ticket.controller;

import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.dto.BulkActionForm;
import com.example.demo.ticket.dto.DefinitionOfDoneForm;
import com.example.demo.ticket.dto.TicketDetailView;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.service.TicketService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class TicketApiController {

    private final TicketService ticketService;
    private final UserService userService;

    public TicketApiController(TicketService ticketService, UserService userService) {
        this.ticketService = ticketService;
        this.userService = userService;
    }

    @PostMapping("/api/tickets/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam TicketStatus status,
                                            @RequestParam(name = "comment", required = false) String comment) {
        Ticket ticket = ticketService.updateStatus(id, status, comment, userService.currentUser());
        return transitionResponse(ticket);
    }

    @PostMapping("/api/tickets/{id}/transition")
    public Map<String, Object> transition(@PathVariable Long id,
                                          @RequestParam(name = "action") String action,
                                          @RequestParam(name = "comment", required = false) String comment) {
        Ticket ticket = ticketService.transition(id, action, comment, userService.currentUser());
        return transitionResponse(ticket);
    }

    private Map<String, Object> transitionResponse(Ticket ticket) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("ok", true);
        response.put("id", ticket.getId());
        response.put("statusKey", ticket.getStatus().getKey());
        response.put("statusLabel", ticket.getStatus().getShortLabel());
        response.put("badgeLabel", ticket.getStatus().getShortLabel());
        response.put("blocked", ticket.isBlocked());
        response.put("message", ticket.getCode() + " movido a " + ticket.getStatus().getShortLabel());
        return response;
    }

    @PostMapping("/api/tickets/{id}/definition-of-done")
    public Map<String, Object> updateDefinitionOfDone(@PathVariable Long id,
                                                      @RequestBody DefinitionOfDoneForm form) {
        ticketService.updateDefinitionOfDone(id, form, userService.currentUser());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("ok", true);
        response.put("complete", form.isComplete());
        response.put("message", form.isComplete()
                ? "Checklist de cierre completado · ya puedes resolver el ticket"
                : "Checklist de cierre actualizado");
        return response;
    }

    @PostMapping("/api/tickets/bulk")
    public Map<String, Object> bulkUpdate(@RequestBody BulkActionForm form) {
        int updated = ticketService.bulkUpdate(form, userService.currentUser());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("ok", true);
        response.put("updated", updated);
        response.put("message", updated == 0
                ? "No hubo cambios: selecciona tickets con un valor distinto."
                : updated + (updated == 1 ? " ticket actualizado" : " tickets actualizados"));
        return response;
    }

    @GetMapping("/api/tickets/{id}/preview")
    public Map<String, Object> preview(@PathVariable Long id) {
        TicketDetailView ticket = ticketService.preview(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", ticket.getId());
        response.put("code", ticket.getCode());
        response.put("title", ticket.getTitle());
        response.put("description", ticket.getDescription());
        response.put("statusKey", ticket.getStatusKey());
        response.put("statusLabel", ticket.getStatusLabel());
        response.put("priorityKey", ticket.getPriorityKey());
        response.put("priorityLabel", ticket.getPriorityLabel());
        response.put("projectName", ticket.getProjectName());
        response.put("projectColor", ticket.getProjectColor());
        response.put("client", ticket.getClient());
        response.put("assigneeName", ticket.getAssignee() == null ? "Sin asignar" : ticket.getAssignee().getName());
        response.put("assigneeInitials", ticket.getAssignee() == null ? "?" : ticket.getAssignee().getInitials());
        response.put("assigneeColor", ticket.getAssignee() == null ? "#94A3B8" : ticket.getAssignee().getAvatarColor());
        response.put("dueLabel", ticket.getDueLabel());
        response.put("slaState", ticket.getSlaState());
        response.put("updatedLabel", ticket.getUpdatedLabel());
        response.put("timeSpentLabel", ticket.getTimeSpentLabel());
        response.put("commentCount", ticket.getPublicCommentCount() + ticket.getInternalNoteCount());
        response.put("timeTrackingActive", ticket.isTimeTrackingActive());
        response.put("canStartTimer", ticket.isCanStartTimer());
        response.put("canStopTimer", ticket.isCanStopTimer());
        response.put("url", "/tickets/" + ticket.getId());
        response.put("repositoryUrl", ticket.getRepositoryUrl());
        return response;
    }

    @PostMapping("/api/tickets/{id}/time/start")
    public Map<String, Object> startTime(@PathVariable Long id) {
        Ticket ticket = ticketService.startTimer(id, userService.currentUser());
        Map<String, Object> response = timerResponse(ticket, "Cronómetro iniciado");
        return response;
    }

    @PostMapping("/api/tickets/{id}/time/stop")
    public Map<String, Object> stopTime(@PathVariable Long id) {
        Ticket ticket = ticketService.stopTimer(id, userService.currentUser());
        Map<String, Object> response = timerResponse(ticket,
                "Cronómetro detenido · " + TimeUtils.preciseDurationLabel(ticket.getTotalSpentSeconds()) + " guardados");
        return response;
    }

    private Map<String, Object> timerResponse(Ticket ticket, String message) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("ok", true);
        response.put("message", message);
        response.put("spentMinutes", ticket.getTimeSpentMinutes());
        response.put("spentSeconds", ticket.getTotalSpentSeconds());
        response.put("startMillis", ticket.getTimeTrackingStartAt() == null ? 0
                : ticket.getTimeTrackingStartAt().atZone(java.time.ZoneId.systemDefault())
                        .toInstant().toEpochMilli());
        response.put("active", ticket.getTimeTrackingStartAt() != null);
        return response;
    }
}
