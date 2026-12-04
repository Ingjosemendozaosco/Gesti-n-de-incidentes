package com.example.demo.web;

import com.example.demo.auth.service.PresenceService;
import com.example.demo.auth.service.SessionAuth;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Latido del navegador para mantener actualizado el estado "en línea".
 * Se llama desde app.js cada pocos minutos mientras la pestaña está abierta.
 */
@RestController
public class PresenceController {

    private final PresenceService presenceService;
    private final SessionAuth sessionAuth;

    public PresenceController(PresenceService presenceService, SessionAuth sessionAuth) {
        this.presenceService = presenceService;
        this.sessionAuth = sessionAuth;
    }

    @GetMapping("/presence/ping")
    public ResponseEntity<Void> ping() {
        presenceService.touch(sessionAuth.userId());
        return ResponseEntity.noContent().build();
    }
}
