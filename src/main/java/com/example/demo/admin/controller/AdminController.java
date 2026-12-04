package com.example.demo.admin.controller;

import com.example.demo.auth.service.AuthService;
import com.example.demo.admin.dto.AdminView;
import com.example.demo.admin.dto.SettingsForm;
import com.example.demo.admin.dto.TeamForm;
import com.example.demo.admin.dto.TeamMemberForm;
import com.example.demo.admin.service.AdminService;
import com.example.demo.admin.service.SystemSettingsService;
import com.example.demo.project.dto.ProjectForm;
import com.example.demo.project.service.ProjectService;
import com.example.demo.team.service.TeamService;
import com.example.demo.team.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final AdminService adminService;
    private final SystemSettingsService settingsService;
    private final UserService userService;
    private final TeamService teamService;
    private final ProjectService projectService;
    private final AuthService authService;

    public AdminController(AdminService adminService, SystemSettingsService settingsService,
                           UserService userService, TeamService teamService, ProjectService projectService,
                           AuthService authService) {
        this.adminService = adminService;
        this.settingsService = settingsService;
        this.userService = userService;
        this.teamService = teamService;
        this.projectService = projectService;
        this.authService = authService;
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        AdminView admin = adminService.build();
        model.addAttribute("admin", admin);
        return "admin/index";
    }

    /** Página única de configuración: SLA, sprint y reglas de auto-asignación. */
    @GetMapping("/configuracion")
    public String configuration(Model model) {
        if (!authService.isAdmin()) {
            return "redirect:/dashboard?denied=1";
        }
        model.addAttribute("admin", adminService.build());
        return "internal/configuration";
    }

    @PostMapping("/admin/settings")
    public String saveSettings(@ModelAttribute SettingsForm form, RedirectAttributes redirectAttributes) {
        settingsService.save(form);
        redirectAttributes.addFlashAttribute("toast", "Configuración de SLA y auto-asignación guardada");
        return "redirect:/configuracion";
    }

    @PostMapping("/admin/team/{id}")
    public String updateMember(@PathVariable Long id, @ModelAttribute TeamMemberForm form,
                               RedirectAttributes redirectAttributes) {
        userService.updateMember(id, form);
        redirectAttributes.addFlashAttribute("toast", "Perfil del desarrollador actualizado");
        return "redirect:/admin";
    }

    @PostMapping("/admin/teams")
    public String createTeam(@ModelAttribute TeamForm form, RedirectAttributes redirectAttributes) {
        try {
            teamService.create(form);
            redirectAttributes.addFlashAttribute("toast", "Equipo agregado al catálogo");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/teams/{id}/toggle")
    public String toggleTeam(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        teamService.toggleActive(id);
        redirectAttributes.addFlashAttribute("toast", "Estado del equipo actualizado");
        return "redirect:/admin";
    }

    @PostMapping("/admin/projects")
    public String createProject(@Valid @ModelAttribute ProjectForm form, BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("toastError", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin";
        }
        try {
            projectService.create(form);
            redirectAttributes.addFlashAttribute("toast", "Proyecto agregado al catálogo");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("toastError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/projects/{id}/toggle")
    public String toggleProject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        projectService.toggleActive(id);
        redirectAttributes.addFlashAttribute("toast", "Estado del proyecto actualizado");
        return "redirect:/admin";
    }
}
