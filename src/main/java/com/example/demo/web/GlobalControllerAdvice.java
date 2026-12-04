package com.example.demo.web;

import com.example.demo.admin.service.SystemSettingsService;
import com.example.demo.auth.service.SessionAuth;
import com.example.demo.notification.service.NotificationService;
import com.example.demo.project.service.ProjectService;
import com.example.demo.shared.domain.Availability;
import com.example.demo.shared.domain.CommentVisibility;
import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.Specialty;
import com.example.demo.shared.domain.TeamRole;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.domain.TicketType;
import com.example.demo.shared.domain.WikiArticleType;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.dto.UserView;
import com.example.demo.team.service.TeamService;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice(annotations = Controller.class)
public class GlobalControllerAdvice {

    private final UserService userService;
    private final TeamService teamService;
    private final ProjectService projectService;
    private final NotificationService notificationService;
    private final TicketService ticketService;
    private final SystemSettingsService settingsService;
    private final SessionAuth sessionAuth;

    public GlobalControllerAdvice(UserService userService, TeamService teamService,
                                  ProjectService projectService,
                                  NotificationService notificationService, TicketService ticketService,
                                  SystemSettingsService settingsService, SessionAuth sessionAuth) {
        this.userService = userService;
        this.teamService = teamService;
        this.projectService = projectService;
        this.notificationService = notificationService;
        this.ticketService = ticketService;
        this.settingsService = settingsService;
        this.sessionAuth = sessionAuth;
    }

    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        // La pantalla de login no necesita (ni puede resolver) el usuario actual.
        if (!sessionAuth.isAuthenticated()) {
            return;
        }
        UserView currentUser = userService.currentUserView();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isAdmin", "admin".equals(currentUser.getRoleKey()));
        model.addAttribute("allUsers", userService.findActiveViews());
        model.addAttribute("allTeams", teamService.findActiveViews());
        model.addAttribute("catalogTeams", teamService.findAllViews());
        model.addAttribute("allProjects", projectService.findActiveViews());
        model.addAttribute("recentNotifications", notificationService.latestForCurrentUser(6));
        model.addAttribute("unreadNotifications", notificationService.unreadForCurrentUser());
        model.addAttribute("todayLabel", TimeUtils.spanishLongDate(LocalDate.now()));
        model.addAttribute("teamName", settingsService.getTeamName());
        model.addAttribute("sprintName", settingsService.getSprintName());
        model.addAttribute("wipLimit", settingsService.wipLimit());

        model.addAttribute("navAll", ticketService.countAll());
        model.addAttribute("navResolved", ticketService.countResolved());
        model.addAttribute("navOpen", ticketService.countOpen());
        model.addAttribute("navMine", ticketService.countMine());
        model.addAttribute("navCreated", ticketService.countCreatedByMe());
        model.addAttribute("navUnassigned", ticketService.countUnassigned());
        model.addAttribute("navCritical", ticketService.countCritical());
        model.addAttribute("navUrgent", ticketService.countUrgent());
        model.addAttribute("navBlocked", ticketService.countBlocked());
        model.addAttribute("navDue", ticketService.countDueSoon());
        model.addAttribute("navBreached", ticketService.countBreached());
        model.addAttribute("navReview", ticketService.countReview());
        model.addAttribute("activeTimer", ticketService.activeTimerForCurrentUser());

        Map<String, Integer> slaHours = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            slaHours.put(priority.name(), settingsService.slaHours(priority));
        }
        model.addAttribute("slaHours", slaHours);

        model.addAttribute("statuses", TicketStatus.values());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("ticketTypes", TicketType.values());
        model.addAttribute("teamRoles", TeamRole.values());
        model.addAttribute("specialties", Specialty.values());
        model.addAttribute("availabilities", Availability.values());
        model.addAttribute("wikiArticleTypes", WikiArticleType.values());
        model.addAttribute("commentVisibilities", CommentVisibility.values());
    }
}
