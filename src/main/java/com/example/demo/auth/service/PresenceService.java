package com.example.demo.auth.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registra la última actividad de cada usuario autenticado.
 * Se usa para mostrar "Desconectado" cuando alguien no tiene sesión activa.
 */
@Service
public class PresenceService {

    /** Minutos sin actividad a partir de los cuales se considera desconectado. */
    private static final long TIMEOUT_MINUTES = 10;

    private final ConcurrentHashMap<Long, LocalDateTime> lastSeen = new ConcurrentHashMap<>();

    public void touch(Long userId) {
        if (userId != null) {
            lastSeen.put(userId, LocalDateTime.now());
        }
    }

    public void offline(Long userId) {
        if (userId != null) {
            lastSeen.remove(userId);
        }
    }

    public boolean isOnline(Long userId) {
        if (userId == null) {
            return false;
        }
        LocalDateTime seen = lastSeen.get(userId);
        return seen != null && ChronoUnit.MINUTES.between(seen, LocalDateTime.now()) <= TIMEOUT_MINUTES;
    }
}
