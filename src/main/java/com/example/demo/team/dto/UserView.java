package com.example.demo.team.dto;

import com.example.demo.shared.domain.Availability;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UserView {

    private Long id;
    private String name;
    private String displayName;
    private String initials;
    private String email;
    private String roleLabel;
    private String roleKey;
    private String roleName;
    private String specialtyLabel;
    private String specialtyKey;
    private String specialtyName;
    private String availabilityLabel;
    private String availabilityKey;
    private String availabilityName;
    private String avatarColor;
    private String shift;
    private int weeklyResolved;
    private boolean active;
    private long activeTickets;
    private long resolvedTickets;
    private int capacityPercent;
    private long reviewTickets;
    private List<TeamView> teams = new ArrayList<>();
    /** IDs de equipos separados por coma, listos para data-user-teams. */
    private String teamKeys = "";

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getInitials() {
        return initials;
    }

    public void setInitials(String initials) {
        this.initials = initials;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRoleLabel() {
        return roleLabel;
    }

    public void setRoleLabel(String roleLabel) {
        this.roleLabel = roleLabel;
    }

    public String getRoleKey() {
        return roleKey;
    }

    public void setRoleKey(String roleKey) {
        this.roleKey = roleKey;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getSpecialtyLabel() {
        return specialtyLabel;
    }

    public void setSpecialtyLabel(String specialtyLabel) {
        this.specialtyLabel = specialtyLabel;
    }

    public String getSpecialtyKey() {
        return specialtyKey;
    }

    public void setSpecialtyKey(String specialtyKey) {
        this.specialtyKey = specialtyKey;
    }

    public String getSpecialtyName() {
        return specialtyName;
    }

    public void setSpecialtyName(String specialtyName) {
        this.specialtyName = specialtyName;
    }

    public String getAvailabilityLabel() {
        return availabilityLabel;
    }

    public void setAvailabilityLabel(String availabilityLabel) {
        this.availabilityLabel = availabilityLabel;
    }

    public String getAvailabilityKey() {
        return availabilityKey;
    }

    public void setAvailabilityKey(String availabilityKey) {
        this.availabilityKey = availabilityKey;
    }

    public String getAvailabilityName() {
        return availabilityName;
    }

    public void setAvailabilityName(String availabilityName) {
        this.availabilityName = availabilityName;
    }

    /** Asigna el estado calculado (etiqueta, clave y nombre) de una sola vez. */
    public void setAvailability(Availability availability) {
        this.availabilityLabel = availability.getLabel();
        this.availabilityKey = availability.getKey();
        this.availabilityName = availability.name();
    }

    public String getAvatarColor() {
        return avatarColor;
    }

    public void setAvatarColor(String avatarColor) {
        this.avatarColor = avatarColor;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public int getWeeklyResolved() {
        return weeklyResolved;
    }

    public void setWeeklyResolved(int weeklyResolved) {
        this.weeklyResolved = weeklyResolved;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public long getActiveTickets() {
        return activeTickets;
    }

    public void setActiveTickets(long activeTickets) {
        this.activeTickets = activeTickets;
    }

    public long getResolvedTickets() {
        return resolvedTickets;
    }

    public void setResolvedTickets(long resolvedTickets) {
        this.resolvedTickets = resolvedTickets;
    }

    public int getCapacityPercent() {
        return capacityPercent;
    }

    public void setCapacityPercent(int capacityPercent) {
        this.capacityPercent = capacityPercent;
    }

    public long getReviewTickets() {
        return reviewTickets;
    }

    public void setReviewTickets(long reviewTickets) {
        this.reviewTickets = reviewTickets;
    }

    public List<TeamView> getTeams() {
        return teams;
    }

    public void setTeams(List<TeamView> teams) {
        this.teams = teams == null ? new ArrayList<>() : teams;
        this.teamKeys = this.teams.stream()
                .map(team -> String.valueOf(team.getId()))
                .collect(Collectors.joining(","));
    }

    public String getTeamKeys() {
        return teamKeys;
    }
}
