package com.example.demo.admin.service;

import com.example.demo.admin.dto.AdminView;
import com.example.demo.admin.dto.DevMetricView;
import com.example.demo.admin.dto.ProjectMetricView;
import com.example.demo.admin.dto.SettingsForm;
import com.example.demo.admin.dto.StatusMetricView;
import com.example.demo.project.dto.ProjectView;
import com.example.demo.project.service.ProjectService;
import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.dto.UserView;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final TicketRepository ticketRepository;
    private final UserService userService;
    private final ProjectService projectService;
    private final SystemSettingsService settingsService;

    public AdminService(TicketRepository ticketRepository, UserService userService,
                        ProjectService projectService, SystemSettingsService settingsService) {
        this.ticketRepository = ticketRepository;
        this.userService = userService;
        this.projectService = projectService;
        this.settingsService = settingsService;
    }

    @Transactional(readOnly = true)
    public AdminView build() {
        List<Ticket> tickets = ticketRepository.findAll();
        List<Ticket> resolved = tickets.stream()
                .filter(t -> t.getStatus() == TicketStatus.RESOLVED && t.getResolvedAt() != null)
                .toList();
        LocalDate today = LocalDate.now();

        AdminView view = new AdminView();
        long avg = averageMinutes(resolved);
        view.setAvgMinutes(avg);
        view.setMttrLabel(TimeUtils.durationLabel(avg));
        view.setClosureRate(TimeUtils.percent(resolved.size(), tickets.size()));
        view.setSlaCompliance(TimeUtils.percent(
                resolved.stream().filter(this::onTime).count(), Math.max(1, resolved.size())));
        view.setTotalTickets(tickets.size());
        view.setResolvedTickets(resolved.size());
        view.setOpenTickets(tickets.stream().filter(t -> t.getStatus().isActive()).count());
        view.setCreatedToday(tickets.stream()
                .filter(t -> t.getCreatedAt().toLocalDate().equals(today)).count());
        view.setCreatedWeek(tickets.stream()
                .filter(t -> !t.getCreatedAt().toLocalDate().isBefore(today.minusDays(6))).count());
        view.setCriticalOpen(tickets.stream()
                .filter(t -> t.getStatus().isActive() && t.getPriority() == Priority.CRITICAL).count());
        view.setUnassignedOpen(tickets.stream()
                .filter(t -> t.getStatus().isActive() && t.getAssignee() == null).count());

        List<UserView> team = userService.findAllViews();
        view.setTeam(team);
        view.setDevMetrics(buildDevMetrics(team, tickets, resolved, today));

        List<ProjectView> projects = projectService.findAllViews();
        view.setProjects(projects);
        view.setProjectMetrics(buildProjectMetrics(projects, tickets, resolved));

        List<StatusMetricView> statuses = new ArrayList<>();
        for (TicketStatus status : TicketStatus.values()) {
            long count = tickets.stream().filter(t -> t.getStatus() == status).count();
            StatusMetricView metric = new StatusMetricView();
            metric.setKey(status.getKey());
            metric.setLabel(status.getShortLabel());
            metric.setCount(count);
            metric.setPercent(TimeUtils.percent(count, tickets.size()));
            statuses.add(metric);
        }
        view.setStatusMetrics(statuses);
        view.setSettings(currentSettings());
        return view;
    }

    private List<DevMetricView> buildDevMetrics(List<UserView> team, List<Ticket> tickets,
                                                List<Ticket> allResolved, LocalDate today) {
        int wip = settingsService.wipLimit();
        List<DevMetricView> metrics = new ArrayList<>();
        for (UserView user : team) {
            List<Ticket> assigned = tickets.stream()
                    .filter(t -> t.getAssignee() != null && t.getAssignee().getId().equals(user.getId()))
                    .toList();
            List<Ticket> devResolved = allResolved.stream()
                    .filter(t -> t.getAssignee() != null && t.getAssignee().getId().equals(user.getId()))
                    .toList();
            long avg = averageMinutes(devResolved);
            DevMetricView metric = new DevMetricView();
            metric.setId(user.getId());
            metric.setName(user.getName());
            metric.setDisplayName(user.getDisplayName());
            metric.setInitials(user.getInitials());
            metric.setColor(user.getAvatarColor());
            metric.setSpecialtyLabel(user.getSpecialtyLabel());
            metric.setRoleLabel(user.getRoleLabel());
            metric.setResolved(devResolved.size());
            metric.setActive(assigned.stream().filter(t -> t.getStatus().isActive()).count());
            metric.setReview(assigned.stream().filter(t -> t.getStatus() == TicketStatus.REVIEW).count());
            metric.setAvgMinutes(avg);
            metric.setMttrLabel(TimeUtils.durationLabel(avg));
            metric.setSlaCompliance(TimeUtils.percent(
                    devResolved.stream().filter(this::onTime).count(), Math.max(1, devResolved.size())));
            metric.setWorkloadPercent(Math.min(100, TimeUtils.percent(
                    assigned.stream().filter(t -> t.getStatus().isActive()).count(), wip)));
            metric.setWeeklyResolved((int) devResolved.stream()
                    .filter(t -> !t.getResolvedAt().toLocalDate().isBefore(today.minusDays(6)))
                    .count());
            metrics.add(metric);
        }
        return metrics;
    }

    private List<ProjectMetricView> buildProjectMetrics(List<ProjectView> projects, List<Ticket> tickets,
                                                        List<Ticket> allResolved) {
        List<ProjectMetricView> metrics = new ArrayList<>();
        for (ProjectView project : projects) {
            List<Ticket> projectTickets = tickets.stream()
                    .filter(t -> t.getProject() != null && t.getProject().getId().equals(project.getId()))
                    .toList();
            List<Ticket> projectResolved = allResolved.stream()
                    .filter(t -> t.getProject() != null && t.getProject().getId().equals(project.getId()))
                    .toList();
            long avg = averageMinutes(projectResolved);
            ProjectMetricView metric = new ProjectMetricView();
            metric.setId(project.getId());
            metric.setName(project.getName());
            metric.setColor(project.getColor());
            metric.setTotal(projectTickets.size());
            metric.setOpen(projectTickets.stream().filter(t -> t.getStatus().isActive()).count());
            metric.setResolved(projectResolved.size());
            metric.setCritical(projectTickets.stream()
                    .filter(t -> t.getStatus().isActive() && t.getPriority() == Priority.CRITICAL).count());
            metric.setAvgMinutes(avg);
            metric.setMttrLabel(TimeUtils.durationLabel(avg));
            metric.setResolvedPercent(TimeUtils.percent(projectResolved.size(), projectTickets.size()));
            metrics.add(metric);
        }
        return metrics;
    }

    private SettingsForm currentSettings() {
        SettingsForm form = new SettingsForm();
        form.setSlaLow(settingsService.getInt("sla_low", 72));
        form.setSlaMedium(settingsService.getInt("sla_medium", 48));
        form.setSlaHigh(settingsService.getInt("sla_high", 24));
        form.setSlaCritical(settingsService.getInt("sla_critical", 4));
        form.setAutoAssignMode(settingsService.autoAssignMode());
        form.setWipLimit(settingsService.wipLimit());
        form.setSprintName(settingsService.getSprintName());
        form.setTeamName(settingsService.getTeamName());
        return form;
    }

    private long averageMinutes(List<Ticket> resolved) {
        return Math.round(resolved.stream()
                .filter(t -> t.getResolvedAt() != null)
                .mapToLong(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes())
                .average().orElse(0));
    }

    private boolean onTime(Ticket ticket) {
        return ticket.getResolvedAt() == null || ticket.getDueAt() == null
                || !ticket.getResolvedAt().isAfter(ticket.getDueAt());
    }
}
