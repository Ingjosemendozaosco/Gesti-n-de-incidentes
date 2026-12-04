package com.example.demo.auth.controller;

import com.example.demo.auth.dto.LoginForm;
import com.example.demo.auth.service.AuthService;
import com.example.demo.auth.service.PresenceService;
import com.example.demo.auth.service.SessionAuth;
import com.example.demo.team.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    private final AuthService authService;
    private final PresenceService presenceService;
    private final SessionAuth sessionAuth;

    public LoginController(AuthService authService, PresenceService presenceService, SessionAuth sessionAuth) {
        this.authService = authService;
        this.presenceService = presenceService;
        this.sessionAuth = sessionAuth;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect, Model model) {
        if (authService.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        model.addAttribute("redirect", redirect);
        return "auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@ModelAttribute("loginForm") LoginForm form,
                          @RequestParam(required = false) String redirect,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        User user = authService.authenticate(form.getEmail(), form.getPassword());
        if (user == null) {
            model.addAttribute("loginError", "Correo o contraseña incorrectos. Inténtalo de nuevo.");
            model.addAttribute("loginForm", form);
            model.addAttribute("redirect", redirect);
            return "auth/login";
        }
        authService.signIn(user);
        presenceService.touch(user.getId());
        redirectAttributes.addFlashAttribute("toast", "Bienvenido, " + user.getDisplayName() + ".");
        return "redirect:" + safeRedirect(redirect);
    }

    @PostMapping("/logout")
    public String logout(RedirectAttributes redirectAttributes) {
        presenceService.offline(sessionAuth.userId());
        authService.signOut();
        redirectAttributes.addFlashAttribute("logoutOk", true);
        return "redirect:/login";
    }

    private String safeRedirect(String redirect) {
        if (redirect == null || redirect.isBlank()
                || !redirect.startsWith("/") || redirect.startsWith("//")) {
            return "/dashboard";
        }
        return redirect;
    }
}
