package com.example.demo.shared.util;

import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public final class TimeUtils {

    private static final String[] MONTHS = {
            "enero", "febrero", "marzo", "abril", "mayo", "junio",
            "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    };
    private static final String[] MONTHS_SHORT = {
            "ene", "feb", "mar", "abr", "may", "jun",
            "jul", "ago", "sep", "oct", "nov", "dic"
    };
    private static final String[] WEEKDAYS = {
            "lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"
    };
    private static final String[] WEEKDAYS_SHORT = {
            "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"
    };

    private TimeUtils() {
    }

    public static String relative(LocalDateTime time) {
        if (time == null) {
            return "";
        }
        LocalDateTime now = LocalDateTime.now();
        long seconds = ChronoUnit.SECONDS.between(time, now);
        if (seconds < 60) {
            return "hace unos segundos";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return "hace " + minutes + " min";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return "hace " + hours + " h";
        }
        long days = hours / 24;
        if (days < 7) {
            return "hace " + days + " d";
        }
        long weeks = days / 7;
        return "hace " + weeks + " sem";
    }

    public static String spanishLongDate(LocalDate date) {
        return WEEKDAYS[date.getDayOfWeek().getValue() - 1] + ", "
                + date.getDayOfMonth() + " de " + MONTHS[date.getMonthValue() - 1];
    }

    public static String monthLabel(YearMonth yearMonth) {
        String month = MONTHS[yearMonth.getMonthValue() - 1];
        return Character.toUpperCase(month.charAt(0)) + month.substring(1) + " " + yearMonth.getYear();
    }

    public static String shortDate(LocalDate date) {
        return date.getDayOfMonth() + " " + MONTHS_SHORT[date.getMonthValue() - 1];
    }

    public static String humanDate(LocalDate date) {
        return date.getDayOfMonth() + " " + MONTHS_SHORT[date.getMonthValue() - 1] + " " + date.getYear();
    }

    public static String dateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.getDayOfMonth() + " " + MONTHS_SHORT[dateTime.getMonthValue() - 1]
                + " · " + String.format("%02d:%02d", dateTime.getHour(), dateTime.getMinute());
    }

    public static String fullDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.getDayOfMonth() + " " + MONTHS[dateTime.getMonthValue() - 1] + " " + dateTime.getYear()
                + ", " + String.format("%02d:%02d", dateTime.getHour(), dateTime.getMinute());
    }

    public static String weekdayShort(LocalDate date) {
        return WEEKDAYS_SHORT[date.getDayOfWeek().getValue() - 1];
    }

    public static String durationLabel(long totalMinutes) {
        if (totalMinutes < 0) {
            totalMinutes = Math.abs(totalMinutes);
        }
        if (totalMinutes < 60) {
            return totalMinutes + "m";
        }
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        if (hours < 24) {
            return minutes == 0 ? hours + "h" : hours + "h " + minutes + "m";
        }
        long days = hours / 24;
        long restHours = hours % 24;
        return restHours == 0 ? days + "d" : days + "d " + restHours + "h";
    }

    public static String fileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format(Locale.US, "%.0f KB", kb);
        }
        double mb = kb / 1024.0;
        return String.format(Locale.US, "%.1f MB", mb);
    }

    public static String slugify(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }

    public static String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase(Locale.ROOT);
    }

    /**
     * Etiqueta exacta para sesiones de trabajo: conserva los segundos en vez
     * de redondear 8m 23s a 9m.
     */
    public static String preciseDurationLabel(long totalSeconds) {
        long seconds = Math.max(0, totalSeconds);
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long rest = seconds % 60;

        StringBuilder label = new StringBuilder();
        if (days > 0) {
            label.append(days).append('d').append(' ');
        }
        if (days > 0 || hours > 0) {
            label.append(hours).append('h').append(' ');
        }
        if (days > 0 || hours > 0 || minutes > 0) {
            label.append(minutes).append('m').append(' ');
        }
        return label.append(rest).append('s').toString();
    }

    /** Segundos transcurridos exactos, sin redondear hacia arriba. */
    public static long secondsBetween(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            return 0;
        }
        return Math.max(0, Duration.between(from, to).getSeconds());
    }

    public static long minutesBetween(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            return 0;
        }
        long seconds = Duration.between(from, to).getSeconds();
        if (seconds <= 0) {
            return 0;
        }
        // Redondea hacia arriba: una sesión de 20 s cuenta como 1 minuto,
        // no como 0, para que el tiempo guardado nunca quede en cero.
        return (seconds + 59) / 60;
    }

    public static int percent(long part, long total) {
        if (total <= 0) {
            return 0;
        }
        return (int) Math.min(100, Math.round(part * 100.0 / total));
    }
}
