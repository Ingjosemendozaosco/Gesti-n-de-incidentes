package com.example.demo.team.service;

import com.example.demo.admin.dto.TeamMemberForm;
import com.example.demo.admin.service.SystemSettingsService;
import com.example.demo.auth.service.PresenceService;
import com.example.demo.auth.service.SessionAuth;
import com.example.demo.shared.domain.Availability;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.dto.TeamMemberView;
import com.example.demo.team.dto.UserView;
import com.example.demo.team.entity.User;
import com.example.demo.team.mapper.UserMapper;
import com.example.demo.team.repository.TeamRepository;
import com.example.demo.team.repository.UserRepository;
import com.example.demo.ticket.dto.TicketCardView;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.mapper.TicketMapper;
import com.example.demo.ticket.repository.TicketCommentRepository;
import com.example.demo.ticket.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;
    private final UserMapper userMapper;
    private final TicketMapper ticketMapper;
    private final SystemSettingsService settingsService;
    private final SessionAuth sessionAuth;
    private final PresenceService presenceService;

    public UserService(UserRepository userRepository, TeamRepository teamRepository,
                       TicketRepository ticketRepository,
                       TicketCommentRepository commentRepository, UserMapper userMapper,
                       TicketMapper ticketMapper, SystemSettingsService settingsService,
                       SessionAuth sessionAuth, PresenceService presenceService) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.userMapper = userMapper;
        this.ticketMapper = ticketMapper;
        this.settingsService = settingsService;
        this.sessionAuth = sessionAuth;
        this.presenceService = presenceService;
    }

    @Transactional(readOnly = true)
    public User currentUser() {
        Long sessionUserId = sessionAuth.userId();
        if (sessionUserId != null) {
            return userRepository.findById(sessionUserId)
                    .orElseThrow(() -> new IllegalStateException("El usuario de la sesión ya no existe"));
        }
        return userRepository.findAllByOrderByIdAsc().stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("No hay usuarios configurados"));
    }

    @Transactional(readOnly = true)
    public UserView currentUserView() {
        return toViewWithStats(currentUser());
    }

    @Transactional(readOnly = true)
    public List<UserView> findActiveViews() {
        return userRepository.findByActiveTrueOrderByIdAsc().stream()
                .map(this::toViewWithStats)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserView> findAllViews() {
        return userRepository.findAllByOrderByIdAsc().stream()
                .map(this::toViewWithStats)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserView findView(Long id) {
        return userRepository.findById(id).map(this::toViewWithStats).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<TeamMemberView> teamMembers() {
        List<TeamMemberView> members = new ArrayList<>();
        int wipLimit = settingsService.wipLimit();
        for (User user : userRepository.findAllByOrderByIdAsc()) {
            TeamMemberView member = new TeamMemberView();
            UserView view = toViewWithStats(user);
            member.setUser(view);
            List<Ticket> active = ticketRepository.findByAssigneeIdOrderByUpdatedAtDesc(user.getId()).stream()
                    .filter(ticket -> ticket.getStatus() != TicketStatus.RESOLVED)
                    .toList();
            List<TicketCardView> cards = new ArrayList<>();
            for (Ticket ticket : active) {
                TicketCardView card = ticketMapper.toCard(ticket);
                card.setCommentCount(commentRepository.countByTicketIdAndVisibility(
                        ticket.getId(), com.example.demo.shared.domain.CommentVisibility.PUBLIC)
                        + commentRepository.countByTicketIdAndVisibility(
                        ticket.getId(), com.example.demo.shared.domain.CommentVisibility.INTERNAL));
                cards.add(card);
            }
            member.setTickets(cards);
            member.setReviewQueue(ticketRepository.findByStatusOrderByUpdatedAtDesc(TicketStatus.REVIEW).stream()
                    .filter(ticket -> ticket.getReviewer() != null && ticket.getReviewer().getId().equals(user.getId()))
                    .map(ticketMapper::toCard)
                    .toList());
            member.setWorkloadPercent(Math.min(100, TimeUtils.percent(active.size(), wipLimit)));
            members.add(member);
        }
        return members;
    }

    @Transactional(readOnly = true)
    public UserView toViewWithStats(User user) {
        UserView view = userMapper.toView(user);
        long active = ticketRepository.countByAssigneeIdAndStatusNot(user.getId(), TicketStatus.RESOLVED);
        long resolved = ticketRepository.countByAssigneeIdAndStatus(user.getId(), TicketStatus.RESOLVED);
        long reviews = ticketRepository.countByReviewerIdAndStatus(user.getId(), TicketStatus.REVIEW);
        long reviewing = ticketRepository.countByAssigneeIdAndStatus(user.getId(), TicketStatus.REVIEW);
        view.setActiveTickets(active);
        view.setResolvedTickets(resolved);
        view.setReviewTickets(reviews);
        view.setCapacityPercent(Math.min(100,
                TimeUtils.percent(active, settingsService.wipLimit())));

        Availability availability = computeAvailability(user, active, reviews + reviewing);
        view.setAvailability(availability);
        return view;
    }

    /**
     * El estado NO se edita a mano: se deriva de la sesión y de los tickets.
     * Desconectado > Ocupado (documentación/revisión) > Resolviendo > Disponible.
     */
    private Availability computeAvailability(User user, long activeTickets, long documentationTickets) {
        if (!user.isActive() || !presenceService.isOnline(user.getId())) {
            return Availability.OFFLINE;
        }
        if (documentationTickets > 0) {
            return Availability.BUSY;
        }
        if (activeTickets > 0 || ticketRepository
                .countByTimeTrackingByIdAndTimeTrackingStartAtIsNotNull(user.getId()) > 0) {
            return Availability.WORKING;
        }
        return Availability.AVAILABLE;
    }

    @Transactional
    public void updateMember(Long id, TeamMemberForm form) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Desarrollador no encontrado"));
        if (form.getRole() != null) {
            user.setRole(form.getRole());
        }
        if (form.getSpecialty() != null) {
            user.setSpecialty(form.getSpecialty());
        }
        // La disponibilidad se calcula automáticamente según tickets y sesión.
        user.setShift(form.getShift());
        user.setActive(form.isActive());
        if (form.getTeamIds() != null) {
            user.setTeams(new LinkedHashSet<>(teamRepository.findAllById(form.getTeamIds())));
        }
        userRepository.save(user);
    }

    @Transactional
    public void save(User user) {
        userRepository.save(user);
    }

    /** Actualiza una preferencia de aviso del usuario de la sesión. */
    @Transactional
    public void updateNotificationPreference(String pref, boolean enabled) {
        User user = currentUser();
        if ("sla".equals(pref)) {
            user.setPrefSla(enabled);
        } else if ("mentions".equals(pref)) {
            user.setPrefMentions(enabled);
        } else if ("assignments".equals(pref)) {
            user.setPrefAssignments(enabled);
        } else {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Preferencia desconocida");
        }
        userRepository.save(user);
    }
}
