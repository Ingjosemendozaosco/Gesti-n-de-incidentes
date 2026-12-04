package com.example.demo.admin.service;

import com.example.demo.admin.dto.SettingsForm;
import com.example.demo.admin.entity.SystemSetting;
import com.example.demo.admin.repository.SystemSettingRepository;
import com.example.demo.shared.domain.Priority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SystemSettingsService {

    private final SystemSettingRepository repository;

    public SystemSettingsService(SystemSettingRepository repository) {
        this.repository = repository;
    }

    public String get(String key, String fallback) {
        return repository.findBySettingKey(key)
                .map(SystemSetting::getSettingValue)
                .filter(value -> value != null && !value.isBlank())
                .orElse(fallback);
    }

    public int getInt(String key, int fallback) {
        try {
            return Integer.parseInt(get(key, String.valueOf(fallback)));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public boolean getBoolean(String key, boolean fallback) {
        return Boolean.parseBoolean(get(key, String.valueOf(fallback)));
    }

    public int slaHours(Priority priority) {
        return switch (priority) {
            case LOW -> getInt("sla_low", 72);
            case MEDIUM -> getInt("sla_medium", 48);
            case HIGH -> getInt("sla_high", 24);
            case CRITICAL -> getInt("sla_critical", 4);
        };
    }

    public String autoAssignMode() {
        return get("auto_assign_mode", "SPECIALTY");
    }

    public int wipLimit() {
        return Math.max(1, getInt("wip_limit", 4));
    }

    public Map<String, String> all() {
        Map<String, String> values = new LinkedHashMap<>();
        repository.findAll().forEach(setting -> values.put(setting.getSettingKey(), setting.getSettingValue()));
        return values;
    }

    public String getTeamName() {
        return get("team_name", "Equipo de Desarrollo");
    }

    public String getSprintName() {
        return get("sprint_name", "Sprint 24 · Estabilidad");
    }

    @Transactional
    public void save(SettingsForm form) {
        put("sla_low", String.valueOf(form.getSlaLow()), "SLA prioridad baja (h)");
        put("sla_medium", String.valueOf(form.getSlaMedium()), "SLA prioridad media (h)");
        put("sla_high", String.valueOf(form.getSlaHigh()), "SLA prioridad alta (h)");
        put("sla_critical", String.valueOf(form.getSlaCritical()), "SLA prioridad crítica (h)");
        put("auto_assign_mode", form.getAutoAssignMode(), "Modo de auto-asignación");
        put("wip_limit", String.valueOf(form.getWipLimit()), "Límite WIP por desarrollador");
        put("sprint_name", form.getSprintName(), "Sprint / guardia actual");
        put("team_name", form.getTeamName(), "Nombre del equipo");
    }

    @Transactional
    public void put(String key, String value, String label) {
        SystemSetting setting = repository.findBySettingKey(key).orElseGet(() -> new SystemSetting(key, value, label));
        setting.setSettingValue(value);
        if (label != null) {
            setting.setLabel(label);
        }
        repository.save(setting);
    }
}
