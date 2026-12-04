package com.example.demo.dashboard.service;

import com.example.demo.admin.service.SystemSettingsService;
import com.example.demo.dashboard.dto.AlertItemView;
import com.example.demo.dashboard.dto.CalendarDayView;
import com.example.demo.dashboard.dto.CalendarView;
import com.example.demo.dashboard.dto.DailyBarView;
import com.example.demo.dashboard.dto.DashboardView;
import com.example.demo.dashboard.dto.ExecutiveSummaryView;
import com.example.demo.dashboard.dto.FeaturedDevView;
import com.example.demo.dashboard.dto.KpiView;
import com.example.demo.dashboard.dto.WorkloadView;
import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.dto.UserView;
import com.example.demo.team.entity.User;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.dto.AuditView;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.mapper.TicketMapper;
import com.example.demo.ticket.repository.AuditEntryRepository;
import com.example.demo.ticket.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DashboardService {

    private final TicketRepository ticketRepository;
    private final AuditEntryRepository auditRepository;
    private final UserService userService;
    private final TicketMapper ticketMapper;
    private final SystemSettingsService settingsService;

    public DashboardService(TicketRepository ticketRepository, AuditEntryRepository auditRepository,
                            UserService userService, TicketMapper ticketMapper,
                            SystemSettingsService settingsService) {
        this.ticketRepository = ticketRepository;
        this.auditRepository = auditRepository;
        this.userService = userService;
        this.ticketMapper = ticketMapper;
        this.settingsService = settingsService;
    }

    @Transactional(readOnly = true)
    public DashboardView build() {
        User current = userService.currentUser();
        List<Ticket> tickets = ticketRepository.findAllByOrderByUpdatedAtDesc();
        List<UserView> users = userService.findActiveViews();
        LocalDate today = LocalDate.now();

        long open = tickets.stream().filter(t -> t.getStatus().isActive()).count();
        long inProgress = tickets.stream()
                .filter(t -> t.getStatus() == TicketStatus.ANALYSIS || t.getStatus() == TicketStatus.DEVELOPMENT)
                .count();
        long blocked = tickets.stream().filter(t -> t.getStatus().isActive() && t.isBlocked()).count();
        long resolvedToday = tickets.stream()
                .filter(t -> t.getResolvedAt() != null && t.getResolvedAt().toLocalDate().equals(today))
                .count();
        long createdToday = tickets.stream()
                .filter(t -> t.getCreatedAt() != null && t.getCreatedAt().toLocalDate().equals(today))
                .count();
        long review = tickets.stream().filter(t -> t.getStatus() == TicketStatus.REVIEW).count();

        DashboardView view = new DashboardView();
        view.setTodayLabel(TimeUtils.spanishLongDate(today) + " · " + settingsService.getTeamName());
        view.setDisplayName(current.getDisplayName());
        view.setGreetingName(current.getName().split("\\s+")[0]);
        view.setTeamName(settingsService.getTeamName());
        view.setOpenTickets(open);
        view.setReviewCount(review);
        view.setSprintName(settingsService.getSprintName());

        List<KpiView> kpis = new ArrayList<>();
        kpis.add(kpi("open", "Tickets Abiertos", open, "inbox", "blue",
                createdToday + " nuevos hoy", createdToday > 0 ? "up" : "neutral", "Sin resolver en el equipo"));
        kpis.add(kpi("progress", "En Progreso", inProgress, "loader", "indigo",
                review + " en revisión", "neutral", "Análisis y desarrollo"));
        kpis.add(kpi("blocked", "Bloqueados", blocked, "alert", "amber",
                blocked > 0 ? "Requieren desbloqueo" : "Todo en orden", blocked > 0 ? "down" : "up", "Fuera del flujo normal"));
        kpis.add(kpi("resolved", "Resueltos hoy", resolvedToday, "check", "green",
                "MTTR " + mttrLabel(tickets), "up", "Cerrados en la jornada"));
        view.setKpis(kpis);

        FeaturedDevView featured = new FeaturedDevView();
        users.stream()
                .max((a, b) -> Integer.compare(a.getWeeklyResolved(), b.getWeeklyResolved()))
                .ifPresent(dev -> {
                    featured.setId(dev.getId());
                    featured.setName(dev.getName());
                    featured.setDisplayName(dev.getDisplayName());
                    featured.setInitials(dev.getInitials());
                    featured.setColor(dev.getAvatarColor());
                    featured.setSpecialtyLabel(dev.getSpecialtyLabel());
                    featured.setResolved(dev.getWeeklyResolved());
                    featured.setActiveTickets(dev.getActiveTickets());
                });
        view.setFeaturedDev(featured);

        // Actividad de los últimos 7 días.
        long last7 = tickets.stream()
                .filter(t -> t.getResolvedAt() != null && !t.getResolvedAt().toLocalDate().isBefore(today.minusDays(6)))
                .count();
        long previous7 = tickets.stream()
                .filter(t -> t.getResolvedAt() != null
                        && !t.getResolvedAt().toLocalDate().isBefore(today.minusDays(13))
                        && t.getResolvedAt().toLocalDate().isBefore(today.minusDays(6)))
                .count();
        view.setResolvedLast7Days(last7);
        int change = trendPercent(last7, previous7);
        view.setResolvedTrend((change >= 0 ? "↑ " : "↓ ") + Math.abs(change) + "% vs. semana anterior");
        view.setResolvedTrendTone(change >= 0 ? "up" : "down");

        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        long max = 0;
        long[] counts = new long[7];
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            counts[i] = tickets.stream()
                    .filter(t -> t.getResolvedAt() != null && t.getResolvedAt().toLocalDate().equals(date))
                    .count();
            max = Math.max(max, counts[i]);
        }
        List<DailyBarView> bars = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            DailyBarView bar = new DailyBarView();
            bar.setLabel(TimeUtils.weekdayShort(date));
            bar.setValue(counts[i]);
            bar.setPercent(max == 0 ? 6 : (int) Math.max(8, Math.round(counts[i] * 100.0 / max)));
            bar.setPeak(max > 0 && counts[i] == max);
            bar.setToday(date.equals(today));
            bars.add(bar);
        }
        view.setDailyBars(bars);

        List<Ticket> active = tickets.stream().filter(t -> t.getStatus().isActive()).toList();
        long criticalUnassigned = active.stream()
                .filter(t -> t.getPriority() == Priority.CRITICAL && t.getAssignee() == null)
                .count();
        LocalDateTime now = LocalDateTime.now();
        List<Ticket> soon = active.stream()
                .filter(t -> t.getDueAt() != null && t.getDueAt().isAfter(now)
                        && t.getDueAt().isBefore(now.plusHours(6)))
                .toList();
        long soonCount = soon.size();
        long breachedCount = active.stream()
                .filter(t -> t.getDueAt() != null && t.getDueAt().isBefore(now))
                .count();
        view.setCriticalUnassigned(criticalUnassigned);
        view.setSlaSoon(soonCount);
        view.setSlaBreached(breachedCount);

        ticketRepository
                .findTopByAssigneeIdAndTimeTrackingEndAtIsNotNullOrderByTimeTrackingEndAtDesc(current.getId())
                .filter(t -> t.getTimeTrackingStartAt() == null)
                .ifPresent(t -> {
                    view.setLastPausedTicketId(t.getId());
                    view.setLastPausedTicketCode(t.getCode());
                    view.setLastPausedTicketTitle(t.getTitle());
                    view.setLastPausedTicketLabel(TimeUtils.relative(t.getTimeTrackingEndAt()));
                });

        List<AlertItemView> alerts = new ArrayList<>();
        AlertItemView criticalAlert = new AlertItemView();
        criticalAlert.setIcon("alert");
        criticalAlert.setTone("red");
        criticalAlert.setTitle(criticalUnassigned + (criticalUnassigned == 1 ? " ticket crítico" : " tickets críticos")
                + " sin asignar");
        criticalAlert.setSubtitle("Requiere atención inmediata");
        criticalAlert.setLink("/tickets?filter=critical");
        alerts.add(criticalAlert);

        AlertItemView slaAlert = new AlertItemView();
        slaAlert.setIcon("clock");
        slaAlert.setTone("amber");
        slaAlert.setTitle(soonCount + (soonCount == 1 ? " ticket próximo" : " tickets próximos") + " a vencer SLA");
        String module = soon.isEmpty() ? "Sin vencimientos en las próximas 6 h"
                : "Módulo " + soon.get(0).getProject().getName();
        slaAlert.setSubtitle(module);
        slaAlert.setLink(soon.isEmpty() ? "/tickets" : "/tickets/" + soon.get(0).getId());
        alerts.add(slaAlert);

        AlertItemView breachedAlert = new AlertItemView();
        breachedAlert.setIcon("alert");
        breachedAlert.setTone("red");
        breachedAlert.setTitle(breachedCount + (breachedCount == 1 ? " ticket con SLA vencido" : " tickets con SLA vencido"));
        breachedAlert.setSubtitle("Requiere escalamiento inmediato");
        breachedAlert.setLink("/tickets?filter=breached");
        alerts.add(breachedAlert);

        AlertItemView reviewAlert = new AlertItemView();
        reviewAlert.setIcon("shield");
        reviewAlert.setTone("indigo");
        reviewAlert.setTitle(review + (review == 1 ? " ticket en revisión (QA)" : " tickets en revisión (QA)"));
        reviewAlert.setSubtitle("Listos para aprobar");
        reviewAlert.setLink("/tickets?status=REVIEW");
        alerts.add(reviewAlert);
        view.setAlerts(alerts);

        view.setCalendar(buildCalendar(today, active));
        view.setWorkload(buildWorkload(users));

        view.setSummary(buildSummary(tickets, createdToday, last7));
        view.setActivities(auditRepository.findTop12ByOrderByCreatedAtDesc().stream()
                .limit(8)
                .map(ticketMapper::toAudit)
                .toList());
        return view;
    }

    private KpiView kpi(String key, String label, long value, String icon, String tone,
                        String trend, String trendTone, String subtitle) {
        KpiView kpi = new KpiView();
        kpi.setKey(key);
        kpi.setLabel(label);
        kpi.setValue(value);
        kpi.setIcon(icon);
        kpi.setTone(tone);
        kpi.setTrend(trend);
        kpi.setTrendTone(trendTone);
        kpi.setSubtitle(subtitle);
        return kpi;
    }

    private CalendarView buildCalendar(LocalDate today, List<Ticket> active) {
        YearMonth month = YearMonth.from(today);
        CalendarView calendar = new CalendarView();
        calendar.setMonthLabel(TimeUtils.monthLabel(month));
        calendar.setSprintName(settingsService.getSprintName());

        List<CalendarDayView> days = new ArrayList<>();
        LocalDate first = month.atDay(1);
        int offset = first.getDayOfWeek().getValue() - 1;
        for (int i = 0; i < offset; i++) {
            CalendarDayView blank = new CalendarDayView();
            blank.setDay(0);
            days.add(blank);
        }
        int eventsInMonth = 0;
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            long events = active.stream()
                    .filter(t -> t.getDueAt() != null && t.getDueAt().toLocalDate().equals(date))
                    .count();
            CalendarDayView cell = new CalendarDayView();
            cell.setDay(day);
            cell.setCurrentMonth(true);
            cell.setToday(date.equals(today));
            cell.setWeekend(date.getDayOfWeek() == DayOfWeek.SATURDAY
                    || date.getDayOfWeek() == DayOfWeek.SUNDAY);
            cell.setEvents((int) events);
            if (events > 0) {
                cell.setEventLabel(events + (events == 1 ? " vence" : " vencen"));
            } else if (cell.isToday()) {
                cell.setEventLabel("Hoy");
            }
            eventsInMonth += events;
            days.add(cell);
        }
        while (days.size() % 7 != 0) {
            CalendarDayView blank = new CalendarDayView();
            blank.setDay(0);
            days.add(blank);
        }
        List<List<CalendarDayView>> weeks = new ArrayList<>();
        for (int i = 0; i < days.size(); i += 7) {
            weeks.add(days.subList(i, i + 7));
        }
        calendar.setWeeks(weeks);
        calendar.setEventCount(eventsInMonth);
        return calendar;
    }

    private List<WorkloadView> buildWorkload(List<UserView> users) {
        int wip = settingsService.wipLimit();
        List<WorkloadView> workload = new ArrayList<>();
        for (UserView user : users) {
            WorkloadView item = new WorkloadView();
            item.setId(user.getId());
            item.setName(user.getName());
            item.setDisplayName(user.getDisplayName());
            item.setInitials(user.getInitials());
            item.setColor(user.getAvatarColor());
            item.setSpecialtyLabel(user.getSpecialtyLabel());
            item.setAvailabilityKey(user.getAvailabilityKey());
            item.setAvailabilityLabel(user.getAvailabilityLabel());
            item.setActiveTickets(user.getActiveTickets());
            item.setCapacityPercent(Math.min(100, TimeUtils.percent(user.getActiveTickets(), wip)));
            item.setOverLimit(user.getActiveTickets() > wip);
            workload.add(item);
        }
        workload.sort((a, b) -> Long.compare(b.getActiveTickets(), a.getActiveTickets()));
        return workload;
    }

    private ExecutiveSummaryView buildSummary(List<Ticket> tickets, long createdToday, long last7) {
        List<Ticket> resolved = tickets.stream()
                .filter(t -> t.getStatus() == TicketStatus.RESOLVED && t.getResolvedAt() != null)
                .toList();
        long avgMinutes = Math.round(resolved.stream()
                .mapToLong(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes())
                .average()
                .orElse(0));
        int closureRate = TimeUtils.percent(resolved.size(), tickets.size());
        LocalDate today = LocalDate.now();
        long recent = resolved.stream()
                .filter(t -> !t.getResolvedAt().toLocalDate().isBefore(today.minusDays(6)))
                .mapToLong(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes())
                .average().stream().mapToLong(Math::round).findFirst().orElse(0);
        long previous = resolved.stream()
                .filter(t -> !t.getResolvedAt().toLocalDate().isBefore(today.minusDays(13))
                        && t.getResolvedAt().toLocalDate().isBefore(today.minusDays(6)))
                .mapToLong(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes())
                .average().stream().mapToLong(Math::round).findFirst().orElse(0);

        ExecutiveSummaryView summary = new ExecutiveSummaryView();
        summary.setMttrLabel(TimeUtils.durationLabel(avgMinutes));
        summary.setAvgLabel(TimeUtils.durationLabel(avgMinutes));
        summary.setClosureRate(closureRate);
        summary.setCreatedToday(createdToday);
        summary.setResolvedWeek(last7);
        summary.setTotalResolved(resolved.size());
        if (recent > 0 && previous > 0) {
            long diff = previous - recent;
            int changePct = (int) Math.round(Math.abs(diff) * 100.0 / previous);
            summary.setMttrTrend((diff >= 0 ? "↓ " : "↑ ") + changePct + "% " + (diff >= 0 ? "más rápido" : "más lento"));
            summary.setMttrTrendTone(diff >= 0 ? "up" : "down");
        } else {
            summary.setMttrTrend("Sin comparativa");
            summary.setMttrTrendTone("neutral");
        }
        int closureChange = trendPercent(resolved.size(), resolved.size());
        summary.setClosureTrend(closureRate + "% del total");
        summary.setClosureTrendTone(closureRate >= 80 ? "up" : "neutral");
        return summary;
    }

    private String mttrLabel(List<Ticket> tickets) {
        long avg = Math.round(tickets.stream()
                .filter(t -> t.getStatus() == TicketStatus.RESOLVED && t.getResolvedAt() != null)
                .mapToLong(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes())
                .average().orElse(0));
        return TimeUtils.durationLabel(avg);
    }

    private int trendPercent(long current, long previous) {
        if (previous == 0) {
            return current > 0 ? 100 : 0;
        }
        return (int) Math.round((current - previous) * 100.0 / previous);
    }
}
