package com.example.demo.dashboard.controller;

import com.example.demo.dashboard.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String dashboard(@RequestParam(required = false) String denied, Model model) {
        if (denied != null) {
            model.addAttribute("toastError",
                    "Solo el administrador puede acceder a Reportes y Configuración.");
        }
        model.addAttribute("dashboard", dashboardService.build());
        return "dashboard/index";
    }
}
