package com.example.demo.project.controller;

import com.example.demo.project.dto.ProjectView;
import com.example.demo.project.service.ProjectService;
import com.example.demo.ticket.dto.TicketCardView;
import com.example.demo.ticket.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProjectController {

    private final ProjectService projectService;
    private final TicketService ticketService;

    public ProjectController(ProjectService projectService, TicketService ticketService) {
        this.projectService = projectService;
        this.ticketService = ticketService;
    }

    @GetMapping("/projects")
    public String projects(Model model) {
        List<ProjectView> projects = projectService.findAllViews();
        List<TicketCardView> tickets = ticketService.filter("all", null, null, null, null, null);
        model.addAttribute("projects", projects);
        model.addAttribute("totalTickets", projects.stream().mapToLong(ProjectView::getTotalTickets).sum());
        model.addAttribute("totalOpen", projects.stream().mapToLong(ProjectView::getOpenTickets).sum());
        model.addAttribute("totalCritical", projects.stream().mapToLong(ProjectView::getCriticalTickets).sum());
        model.addAttribute("unassigned", tickets.stream().filter(t -> !t.isAssigned()).count());
        return "projects/index";
    }
}
