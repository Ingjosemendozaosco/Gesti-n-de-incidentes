package com.example.demo.notification.controller;

import com.example.demo.notification.service.NotificationService;
import com.example.demo.team.entity.User;
import com.example.demo.team.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {
        User current = userService.currentUser();
        model.addAttribute("notifications", notificationService.allForCurrentUser());
        model.addAttribute("unread", notificationService.unreadForCurrentUser());
        model.addAttribute("prefSla", current.isPrefSla());
        model.addAttribute("prefMentions", current.isPrefMentions());
        model.addAttribute("prefAssignments", current.isPrefAssignments());
        return "notifications/index";
    }

    @PostMapping("/notifications/read-all")
    public String readAll(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        notificationService.markAllReadForCurrentUser();
        redirectAttributes.addFlashAttribute("toast", "Notificaciones marcadas como leídas");
        return "redirect:" + safeReferer(request.getHeader("Referer"));
    }

    @GetMapping("/notifications/{id}/open")
    public String open(@PathVariable Long id) {
        String link = notificationService.open(id);
        if (link == null || link.contains("://")) {
            link = "/notifications";
        }
        return "redirect:" + link;
    }

    /** Guarda las preferencias de aviso del usuario y devuelve el estado aplicado. */
    @PostMapping("/api/notifications/preferences")
    @ResponseBody
    public Map<String, Object> updatePreference(@RequestParam String pref, @RequestParam boolean enabled) {
        userService.updateNotificationPreference(pref, enabled);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("ok", true);
        response.put("pref", pref);
        response.put("enabled", enabled);
        return response;
    }

    private String safeReferer(String referer) {
        if (referer == null || referer.isBlank() || referer.contains("://")) {
            return "/notifications";
        }
        return referer;
    }
}
