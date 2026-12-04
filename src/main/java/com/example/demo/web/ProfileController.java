package com.example.demo.web;

import com.example.demo.auth.util.PasswordUtils;
import com.example.demo.team.entity.User;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Perfil del usuario autenticado. La disponibilidad ya no se edita aquí:
 * se calcula automáticamente a partir de los tickets y de la sesión.
 */
@Controller
public class ProfileController {

    private final UserService userService;
    private final TicketService ticketService;

    public ProfileController(UserService userService, TicketService ticketService) {
        this.userService = userService;
        this.ticketService = ticketService;
    }

    @GetMapping("/perfil")
    public String profile(Model model) {
        User current = userService.currentUser();
        model.addAttribute("profile", userService.findView(current.getId()));
        model.addAttribute("merits", ticketService.meritsByUser(current.getId()));
        model.addAttribute("passwordForm", new PasswordForm());
        return "profile/index";
    }

    @PostMapping("/perfil/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.currentUser();
        if (!PasswordUtils.matches(currentPassword, user.getPasswordHash())) {
            redirectAttributes.addFlashAttribute("toastError", "La contraseña actual no es correcta.");
            return "redirect:/perfil";
        }
        if (newPassword == null || newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("toastError", "La nueva contraseña debe tener al menos 6 caracteres.");
            return "redirect:/perfil";
        }
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("toastError", "La confirmación no coincide con la nueva contraseña.");
            return "redirect:/perfil";
        }
        user.setPasswordHash(PasswordUtils.hash(newPassword));
        userService.save(user);
        redirectAttributes.addFlashAttribute("toast", "Contraseña actualizada correctamente.");
        return "redirect:/perfil";
    }

    /** Formulario auxiliar para el binding del template. */
    public static class PasswordForm {
        private String currentPassword;
        private String newPassword;
        private String confirmPassword;

        public String getCurrentPassword() {
            return currentPassword;
        }

        public void setCurrentPassword(String currentPassword) {
            this.currentPassword = currentPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }

        public String getConfirmPassword() {
            return confirmPassword;
        }

        public void setConfirmPassword(String confirmPassword) {
            this.confirmPassword = confirmPassword;
        }
    }
}
