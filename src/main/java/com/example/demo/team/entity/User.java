package com.example.demo.team.entity;

import com.example.demo.shared.domain.Availability;
import com.example.demo.shared.domain.AvailabilityConverter;
import com.example.demo.shared.domain.Specialty;
import com.example.demo.shared.domain.TeamRole;
import jakarta.persistence.Convert;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "team_users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 40)
    private String displayName;

    @Column(nullable = false, length = 4)
    private String initials;

    @Column(nullable = false, length = 140)
    private String email;

    @Column(length = 64)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TeamRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Specialty specialty;

    @Convert(converter = AvailabilityConverter.class)
    @Column(nullable = false, length = 20)
    private Availability availability = Availability.AVAILABLE;

    @Column(nullable = false, length = 10)
    private String avatarColor;

    @Column(nullable = false)
    private int weeklyResolved;

    @Column(length = 40)
    private String shift;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean prefSla = true;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean prefMentions = true;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean prefAssignments = true;

    /** Un desarrollador puede pertenecer a varios equipos creados por el administrador. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "team_user_memberships",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "team_id"))
    private Set<Team> teams = new HashSet<>();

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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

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

    public String getAvatarColor() {
        return avatarColor;
    }

    public void setAvatarColor(String avatarColor) {
        this.avatarColor = avatarColor;
    }

    public int getWeeklyResolved() {
        return weeklyResolved;
    }

    public void setWeeklyResolved(int weeklyResolved) {
        this.weeklyResolved = weeklyResolved;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isPrefSla() {
        return prefSla;
    }

    public void setPrefSla(boolean prefSla) {
        this.prefSla = prefSla;
    }

    public boolean isPrefMentions() {
        return prefMentions;
    }

    public void setPrefMentions(boolean prefMentions) {
        this.prefMentions = prefMentions;
    }

    public boolean isPrefAssignments() {
        return prefAssignments;
    }

    public void setPrefAssignments(boolean prefAssignments) {
        this.prefAssignments = prefAssignments;
    }

    public Set<Team> getTeams() {
        return teams;
    }

    public void setTeams(Set<Team> teams) {
        this.teams = teams == null ? new HashSet<>() : teams;
    }
}
