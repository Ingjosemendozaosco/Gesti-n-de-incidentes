package com.example.demo.team.mapper;

import com.example.demo.team.dto.TeamView;
import com.example.demo.team.dto.UserView;
import com.example.demo.team.entity.Team;
import com.example.demo.team.entity.User;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class UserMapper {

    public UserView toView(User user) {
        if (user == null) {
            return null;
        }
        UserView view = new UserView();
        view.setId(user.getId());
        view.setName(user.getName());
        view.setDisplayName(user.getDisplayName());
        view.setInitials(user.getInitials());
        view.setEmail(user.getEmail());
        view.setRoleLabel(user.getRole().getLabel());
        view.setRoleKey(user.getRole().getKey());
        view.setRoleName(user.getRole().name());
        view.setSpecialtyLabel(user.getSpecialty().getLabel());
        view.setSpecialtyKey(user.getSpecialty().getKey());
        view.setSpecialtyName(user.getSpecialty().name());
        view.setAvailabilityLabel(user.getAvailability().getLabel());
        view.setAvailabilityKey(user.getAvailability().getKey());
        view.setAvailabilityName(user.getAvailability().name());
        view.setAvatarColor(user.getAvatarColor());
        view.setShift(user.getShift());
        view.setWeeklyResolved(user.getWeeklyResolved());
        view.setActive(user.isActive());
        view.setTeams(toTeamViews(user));
        return view;
    }

    private List<TeamView> toTeamViews(User user) {
        if (user.getTeams() == null || user.getTeams().isEmpty()) {
            return List.of();
        }
        return user.getTeams().stream()
                .sorted(Comparator.comparing(Team::getName))
                .map(team -> {
                    TeamView view = new TeamView();
                    view.setId(team.getId());
                    view.setName(team.getName());
                    view.setColor(team.getColor());
                    view.setActive(team.isActive());
                    return view;
                })
                .toList();
    }
}
