package com.example.demo.auth.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Guarda el identificador y el rol del usuario autenticado en la sesión HTTP.
 */
@Component
public class SessionAuth {

    public static final String SESSION_KEY = "AUTH_USER_ID";
    public static final String ROLE_KEY = "AUTH_ROLE";

    public Long userId() {
        Object value = attribute(SESSION_KEY);
        return value instanceof Long id ? id : null;
    }

    public String roleKey() {
        Object value = attribute(ROLE_KEY);
        return value instanceof String role ? role : null;
    }

    public boolean isAuthenticated() {
        return userId() != null;
    }

    public boolean isAdmin() {
        return "admin".equals(roleKey());
    }

    public void signIn(Long userId, String roleKey) {
        HttpSession session = session(true);
        if (session != null) {
            session.setAttribute(SESSION_KEY, userId);
            session.setAttribute(ROLE_KEY, roleKey);
        }
    }

    public void signOut() {
        HttpSession session = session(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private Object attribute(String key) {
        HttpSession session = session(false);
        return session == null ? null : session.getAttribute(key);
    }

    private HttpSession session(boolean create) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            return servletAttributes.getRequest().getSession(create);
        }
        return null;
    }
}
