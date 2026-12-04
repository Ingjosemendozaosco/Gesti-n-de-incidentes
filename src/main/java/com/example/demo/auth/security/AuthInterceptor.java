package com.example.demo.auth.security;

import com.example.demo.auth.service.PresenceService;
import com.example.demo.auth.service.SessionAuth;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * Bloquea el acceso a las páginas y APIs cuando no hay sesión iniciada.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final SessionAuth sessionAuth;
    private final PresenceService presenceService;

    public AuthInterceptor(SessionAuth sessionAuth, PresenceService presenceService) {
        this.sessionAuth = sessionAuth;
        this.presenceService = presenceService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String uri = request.getRequestURI();

        if (sessionAuth.isAuthenticated()) {
            presenceService.touch(sessionAuth.userId());
            // Reportes, configuración y mantenimiento de catálogos: solo administrador.
            if ((uri.startsWith("/admin") || uri.startsWith("/configuracion")) && !sessionAuth.isAdmin()) {
                response.sendRedirect(request.getContextPath() + "/dashboard?denied=1");
                return false;
            }
            return true;
        }

        if (uri.startsWith("/api/")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"No autenticado\"}");
            return false;
        }

        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
