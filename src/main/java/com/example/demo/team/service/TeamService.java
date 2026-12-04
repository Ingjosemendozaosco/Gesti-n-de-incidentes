package com.example.demo.team.service;

import com.example.demo.admin.dto.TeamForm;
import com.example.demo.team.dto.TeamView;
import com.example.demo.team.entity.Team;
import com.example.demo.team.repository.TeamRepository;
import com.example.demo.team.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public TeamService(TeamRepository teamRepository, UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TeamView> findActiveViews() {
        return teamRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(this::toView)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TeamView> findAllViews() {
        return teamRepository.findAllByOrderByNameAsc().stream()
                .map(this::toView)
                .toList();
    }

    @Transactional
    public void create(TeamForm form) {
        String name = form.getName() == null ? "" : form.getName().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Escribe el nombre del equipo.");
        }
        if (teamRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new IllegalArgumentException("Ya existe un equipo con ese nombre.");
        }
        Team team = new Team();
        team.setName(name);
        String color = form.getColor() == null ? "" : form.getColor().trim();
        team.setColor(color.matches("#[0-9A-Fa-f]{6}") ? color : "#1D63ED");
        team.setActive(true);
        teamRepository.save(team);
    }

    @Transactional
    public void toggleActive(Long id) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Equipo no encontrado"));
        team.setActive(!team.isActive());
        teamRepository.save(team);
    }

    private TeamView toView(Team team) {
        TeamView view = new TeamView();
        view.setId(team.getId());
        view.setName(team.getName());
        view.setColor(team.getColor());
        view.setActive(team.isActive());
        view.setMemberCount(userRepository.countByTeamsId(team.getId()));
        return view;
    }
}
