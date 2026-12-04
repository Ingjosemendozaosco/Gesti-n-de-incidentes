package com.example.demo.admin.dto;

import com.example.demo.shared.domain.Availability;
import com.example.demo.shared.domain.Specialty;
import com.example.demo.shared.domain.TeamRole;

import java.util.ArrayList;
import java.util.List;

public class TeamMemberForm {

    private TeamRole role;
    private Specialty specialty;
    private Availability availability;
    private String shift;
    private boolean active;
    private List<Long> teamIds = new ArrayList<>();

    public TeamRole getRole() {
        return role;
    }

    public void setRole(TeamRole role) {
        this.role = role;
    }

    public Specialty getSpecialty() {
        return specialty;
    }

    public void setSpecialty(Specialty specialty) {
        this.specialty = specialty;
    }

    public Availability getAvailability() {
        return availability;
    }

    public void setAvailability(Availability availability) {
        this.availability = availability;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<Long> getTeamIds() {
        return teamIds;
    }

    public void setTeamIds(List<Long> teamIds) {
        this.teamIds = teamIds == null ? new ArrayList<>() : teamIds;
    }
}
