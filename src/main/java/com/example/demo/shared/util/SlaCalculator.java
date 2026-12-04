package com.example.demo.shared.util;

import com.example.demo.shared.domain.TicketStatus;

import java.time.Duration;
import java.time.LocalDateTime;

public final class SlaCalculator {

    private SlaCalculator() {
    }

    public record SlaView(String state, String label, String detail, int percent, boolean breached) {
    }

    public static SlaView compute(LocalDateTime createdAt, LocalDateTime dueAt,
                                  LocalDateTime resolvedAt, TicketStatus status) {
        LocalDateTime now = LocalDateTime.now();
        if (dueAt == null) {
            return new SlaView("none", "Sin SLA", "Sin objetivo definido", 0, false);
        }
        if (status == TicketStatus.RESOLVED) {
            boolean onTime = resolvedAt == null || !resolvedAt.isAfter(dueAt);
            if (onTime) {
                return new SlaView("ok", "Cumplido", "Resuelto dentro del SLA", 100, false);
            }
            long late = Duration.between(dueAt, resolvedAt).toMinutes();
            return new SlaView("breached", "Fuera de SLA", "Resuelto " + TimeUtils.durationLabel(late) + " tarde", 100, true);
        }

        long total = Math.max(1, Duration.between(createdAt, dueAt).toMinutes());
        long remaining = Duration.between(now, dueAt).toMinutes();
        int percent = (int) Math.max(0, Math.min(100, Math.round((total - remaining) * 100.0 / total)));

        if (remaining <= 0) {
            return new SlaView("breached", "Vencido hace " + TimeUtils.durationLabel(-remaining),
                    "Objetivo: " + TimeUtils.dateTime(dueAt), 100, true);
        }

        String state;
        if (remaining <= 120 || percent >= 85) {
            state = "critical";
        } else if (remaining <= 360 || percent >= 60) {
            state = "warning";
        } else {
            state = "ok";
        }
        return new SlaView(state, TimeUtils.durationLabel(remaining) + " restantes",
                "Vence " + TimeUtils.dateTime(dueAt), percent, false);
    }
}
