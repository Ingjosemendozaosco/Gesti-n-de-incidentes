package com.example.demo.team.controller;

import com.example.demo.team.dto.TeamMemberView;
import com.example.demo.team.dto.UserView;
import com.example.demo.team.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class TeamController {

    private final UserService userService;

    public TeamController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/team")
    public String team(Model model) {
        List<TeamMemberView> members = userService.teamMembers();
        List<UserView> users = members.stream().map(TeamMemberView::getUser).toList();
        model.addAttribute("members", members);
        model.addAttribute("teamSize", users.size());
        model.addAttribute("availableCount", users.stream()
                .filter(u -> "available".equals(u.getAvailabilityKey())).count());
        model.addAttribute("workingCount", users.stream()
                .filter(u -> "working".equals(u.getAvailabilityKey())).count());
        model.addAttribute("busyCount", users.stream()
                .filter(u -> "busy".equals(u.getAvailabilityKey())).count());
        model.addAttribute("offlineCount", users.stream()
                .filter(u -> "offline".equals(u.getAvailabilityKey())).count());
        model.addAttribute("totalActive", users.stream().mapToLong(UserView::getActiveTickets).sum());
        model.addAttribute("totalResolved", users.stream().mapToLong(UserView::getResolvedTickets).sum());
        model.addAttribute("avgLoad", users.isEmpty() ? 0
                : Math.round(users.stream().mapToLong(UserView::getActiveTickets).average().orElse(0)));
        return "team/index";
    }
}
