package com.example.demo.ticket.controller;

import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.dto.CommentForm;
import com.example.demo.ticket.dto.DefinitionOfDoneForm;
import com.example.demo.ticket.dto.PropertyForm;
import com.example.demo.ticket.dto.TicketCardView;
import com.example.demo.ticket.dto.TicketDetailView;
import com.example.demo.ticket.dto.TicketForm;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Controller
public class TicketController {

    private final TicketService ticketService;
    private final UserService userService;

    public TicketController(TicketService ticketService, UserService userService) {
        this.ticketService = ticketService;
        this.userService = userService;
    }

    @GetMapping("/tickets")
    public String index(@RequestParam(name = "view", defaultValue = "list") String view,
                        @RequestParam(name = "filter", defaultValue = "all") String filter,
                        @RequestParam(name = "q", required = false) String query,
                        @RequestParam(name = "project", required = false) Long projectId,
                        @RequestParam(name = "priority", required = false) Priority priority,
                        @RequestParam(name = "assignee", required = false) Long assigneeId,
                        @RequestParam(name = "status", required = false) TicketStatus status,
                        Model model) {
        return renderTickets("tickets/index", "all", view, filter, query, projectId, priority, assigneeId, status, model);
    }

    @GetMapping("/tickets/mine")
    public String mine(Model model) {
        return renderTickets("tickets/mine", "mine", "list", "mine", null, null, null, null, null, model);
    }

    @GetMapping("/tickets/urgent")
    public String urgent(Model model) {
        return renderTickets("tickets/urgent", "urgent", "list", "urgent", null, null, null, null, null, model);
    }

    /** Vistas operativas: cada filtro tiene su propia página, sin controles de filtrado. */
    @GetMapping("/tickets/filters/{filter}")
    public String filtered(@PathVariable String filter, Model model) {
        String safeFilter = FILTER_LABELS.containsKey(filter) ? filter : "all";
        return renderTickets("tickets/filtered", safeFilter, "list", safeFilter,
                null, null, null, null, null, model);
    }

    private static final Map<String, String> FILTER_LABELS = Map.ofEntries(
            Map.entry("all", "Todos los tickets"),
            Map.entry("created", "Creados por mí"),
            Map.entry("unassigned", "Sin asignar"),
            Map.entry("critical", "Tickets críticos"),
            Map.entry("blocked", "Tickets bloqueados"),
            Map.entry("due", "SLA por vencer"),
            Map.entry("breached", "SLA vencidos"),
            Map.entry("review", "Pendientes de revisión"),
            Map.entry("qa", "En QA"),
            Map.entry("resolved", "Tickets resueltos")
    );

    private String renderTickets(String template, String defaultFilter, String view, String filter,
                                 String query, Long projectId, Priority priority, Long assigneeId,
                                 TicketStatus status, Model model) {
        List<TicketCardView> tickets = ticketService.filter(filter, query, projectId, priority, assigneeId, status);
        boolean kanban = "kanban".equalsIgnoreCase(view);
        model.addAttribute("tickets", tickets);
        model.addAttribute("viewMode", kanban ? "kanban" : "list");
        model.addAttribute("activeFilter", filter);
        model.addAttribute("filterLabel", FILTER_LABELS.getOrDefault(filter, "Todos los tickets"));
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("selectedProject", projectId);
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("selectedAssignee", assigneeId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("hasFilters", (query != null && !query.isBlank()) || projectId != null
                || priority != null || assigneeId != null || status != null || !defaultFilter.equals(filter));
        if (kanban) {
            model.addAttribute("columns", ticketService.kanban(tickets));
        }
        return template;
    }

    @GetMapping("/tickets/{id}")
    public String detail(@PathVariable Long id, Model model) {
        TicketDetailView ticket = ticketService.detail(id);
        model.addAttribute("ticket", ticket);

        PropertyForm properties = new PropertyForm();
        properties.setStatus(TicketStatus.valueOf(ticket.getStatusKey().toUpperCase()));
        properties.setPriority(Priority.valueOf(ticket.getPriorityKey().toUpperCase()));
        properties.setAssigneeId(ticket.getAssignee() == null ? null : ticket.getAssignee().getId());
        properties.setReviewerId(ticket.getReviewer() == null ? null : ticket.getReviewer().getId());
        properties.setTags(ticket.getTagsText());
        properties.setBlocked(ticket.isBlocked());
        properties.setTimeSpentMinutes(ticket.getTimeSpentMinutes());
        model.addAttribute("propertyForm", properties);

        DefinitionOfDoneForm dodForm = new DefinitionOfDoneForm();
        dodForm.setDodTested(ticket.isDodTested());
        dodForm.setDodReviewed(ticket.isDodReviewed());
        dodForm.setDodDocumented(ticket.isDodDocumented());
        model.addAttribute("dodForm", dodForm);

        model.addAttribute("commentForm", new CommentForm());
        CommentForm internal = new CommentForm();
        internal.setVisibility(com.example.demo.shared.domain.CommentVisibility.INTERNAL);
        model.addAttribute("internalCommentForm", internal);
        return "tickets/detail";
    }

    @PostMapping("/tickets")
    public String create(@Valid @ModelAttribute("ticketForm") TicketForm form,
                         BindingResult bindingResult,
                         @RequestHeader(value = "Referer", required = false) String referer,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("toastError",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:" + safeReferer(referer);
        }
        try {
            Ticket ticket = ticketService.create(form, userService.currentUser());
            redirectAttributes.addFlashAttribute("toast", "Ticket " + ticket.getCode() + " creado correctamente");
            return "redirect:/tickets/" + ticket.getId();
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getMessage());
            return "redirect:" + safeReferer(referer);
        }
    }

    @PostMapping("/tickets/{id}/comments")
    public String addComment(@PathVariable Long id,
                             @Valid @ModelAttribute("commentForm") CommentForm form,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("toastError", "Escribe un comentario antes de enviarlo");
            return "redirect:/tickets/" + id + "#comments";
        }
        boolean internal = form.getVisibility() == com.example.demo.shared.domain.CommentVisibility.INTERNAL;
        try {
            ticketService.addComment(id, form, userService.currentUser());
            redirectAttributes.addFlashAttribute("toast", internal ? "Nota interna guardada" : "Comentario publicado");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getReason());
        }
        return "redirect:/tickets/" + id + (internal ? "#internal-notes" : "#comments");
    }

    @PostMapping("/tickets/{id}/properties")
    public String updateProperties(@PathVariable Long id,
                                   @ModelAttribute("propertyForm") PropertyForm form,
                                   RedirectAttributes redirectAttributes) {
        try {
            ticketService.updateProperties(id, form, userService.currentUser());
            redirectAttributes.addFlashAttribute("toast", "Propiedades actualizadas · cambio registrado en auditoría");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getReason());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/tickets/{id}/transition")
    public String transition(@PathVariable Long id,
                             @RequestParam(name = "action") String action,
                             @RequestParam(name = "comment", required = false) String comment,
                             RedirectAttributes redirectAttributes) {
        try {
            Ticket ticket = ticketService.transition(id, action, comment, userService.currentUser());
            redirectAttributes.addFlashAttribute("toast",
                    ticket.getCode() + " movido a " + ticket.getStatus().getShortLabel());
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getReason());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getMessage());
        }
        return "redirect:/tickets/" + id + "#ticketFlow";
    }

    @PostMapping("/tickets/{id}/definition-of-done")
    public String updateDefinitionOfDone(@PathVariable Long id,
                                         @ModelAttribute("dodForm") DefinitionOfDoneForm form,
                                         RedirectAttributes redirectAttributes) {
        try {
            ticketService.updateDefinitionOfDone(id, form, userService.currentUser());
            redirectAttributes.addFlashAttribute("toast", form.isComplete()
                    ? "Checklist de cierre completado · ya puedes resolver el ticket"
                    : "Checklist de cierre actualizado");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getReason());
        }
        return "redirect:/tickets/" + id + "#dod";
    }

    @PostMapping("/tickets/{id}/duplicates")
    public String mergeDuplicate(@PathVariable Long id,
                                 @RequestParam(name = "childCode") String childCode,
                                 @RequestParam(name = "impactSummary", required = false) String impactSummary,
                                 RedirectAttributes redirectAttributes) {
        try {
            ticketService.mergeDuplicate(id, childCode, impactSummary, userService.currentUser());
            redirectAttributes.addFlashAttribute("toast", "Reporte duplicado agrupado bajo este ticket");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getReason());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getMessage());
        }
        return "redirect:/tickets/" + id + "#duplicates";
    }

    @PostMapping("/tickets/{id}/time/start")
    public String startTime(@PathVariable Long id,
                            @RequestHeader(value = "Referer", required = false) String referer,
                            RedirectAttributes redirectAttributes) {
        try {
            ticketService.startTimer(id, userService.currentUser());
            redirectAttributes.addFlashAttribute("toast", "Cronómetro iniciado · el tiempo se registrará automáticamente");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getReason());
        }
        // Permite iniciar desde la lista o el Kanban sin perder la vista actual.
        return "redirect:" + safeReturnPath(referer, id);
    }

    @PostMapping("/tickets/{id}/time/stop")
    public String stopTime(@PathVariable Long id,
                           @RequestHeader(value = "Referer", required = false) String referer,
                           RedirectAttributes redirectAttributes) {
        try {
            ticketService.stopTimer(id, userService.currentUser());
            redirectAttributes.addFlashAttribute("toast", "Cronómetro detenido · tiempo guardado en el ticket");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getReason());
        }
        return "redirect:" + safeReturnPath(referer, id);
    }

    /**
     * Devuelve solo la ruta y los parámetros del Referer (nunca otro host),
     * para recargar la misma lista o tablero tras iniciar/detener el cronómetro.
     */
    private String safeReturnPath(String referer, Long ticketId) {
        String fallback = "/tickets/" + ticketId;
        if (referer == null || referer.isBlank()) {
            return fallback;
        }
        try {
            URI uri = URI.create(referer);
            String path = uri.getRawPath();
            String query = uri.getRawQuery();
            if (path == null || !path.startsWith("/") || path.startsWith("//")) {
                return fallback;
            }
            return query == null || query.isBlank() ? path : path + "?" + query;
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }

    private String safeReferer(String referer) {
        if (referer == null || referer.isBlank() || referer.contains("://")) {
            return "/tickets";
        }
        return referer;
    }
}
