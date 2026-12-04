package com.example.demo.config;

import com.example.demo.admin.entity.SystemSetting;
import com.example.demo.admin.repository.SystemSettingRepository;
import com.example.demo.auth.util.PasswordUtils;
import com.example.demo.notification.entity.Notification;
import com.example.demo.notification.repository.NotificationRepository;
import com.example.demo.project.entity.Project;
import com.example.demo.project.repository.ProjectRepository;
import com.example.demo.shared.domain.Availability;
import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.Specialty;
import com.example.demo.shared.domain.TeamRole;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.domain.TicketType;
import com.example.demo.ticket.entity.Tag;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.repository.AuditEntryRepository;
import com.example.demo.ticket.repository.TagRepository;
import com.example.demo.ticket.repository.TicketAttachmentRepository;
import com.example.demo.ticket.repository.TicketCommentRepository;
import com.example.demo.ticket.repository.TicketRepository;
import com.example.demo.team.entity.Team;
import com.example.demo.team.entity.User;
import com.example.demo.team.repository.TeamRepository;
import com.example.demo.team.repository.UserRepository;
import com.example.demo.wiki.entity.WikiArticle;
import com.example.demo.wiki.repository.WikiArticleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Datos de prueba mínimos: 5 usuarios (1 administrador y 4 con rol),
 * 3 equipos, 1 proyecto genérico y 3 tickets.
 *
 * Si la base de datos venía de la demo anterior (tickets INC-101..INC-128),
 * se limpian una sola vez y se reemplazan por este conjunto básico.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final String SEED_VERSION_KEY = "demo_seed_version";
    private static final String SEED_VERSION = "minimal-3";

    /** Solo se limpia lo que creaba la demo anterior; nada del usuario. */
    private static final Set<String> OLD_PROJECT_KEYS = Set.of("FRONTEND", "API", "DB", "INFRA");
    private static final Set<String> OLD_TAGS = Set.of(
            "auth", "api", "hotfix", "frontend", "backend", "db", "infra", "performance",
            "pagos", "checkout", "ui", "devops", "ssl", "redis", "gateway", "ci",
            "refactor", "a11y", "webhooks", "seguridad", "safari", "sql", "migracion",
            "encoding", "disco", "monitoreo", "backups", "cdn", "enterprise", "datos",
            "validacion", "worker", "copy");

    /** 1 administrador + 4 personas con rol DEVELOPER/QA. */
    private static final List<DemoUserSpec> DEMO_USERS = List.of(
            new DemoUserSpec("Valentina Ríos", "Valentina", "VR", "valentina@devdesk.io",
                    TeamRole.ADMIN, Specialty.FRONTEND, "#1D63ED", 12, "Turno mañana"),
            new DemoUserSpec("Carlos Mendoza", "Carlos", "CM", "carlos@devdesk.io",
                    TeamRole.DEVELOPER, Specialty.BACKEND, "#6366F1", 18, "Turno mañana"),
            new DemoUserSpec("Andrés Silva", "Andrés", "AS", "andres@devdesk.io",
                    TeamRole.DEVELOPER, Specialty.DEVOPS, "#F59E0B", 9, "Turno tarde"),
            new DemoUserSpec("Mariana Torres", "Mariana", "MT", "mariana@devdesk.io",
                    TeamRole.QA, Specialty.FULLSTACK, "#10B981", 14, "Turno tarde"),
            new DemoUserSpec("Lucía Herrera", "Lucía", "LH", "lucia@devdesk.io",
                    TeamRole.DEVELOPER, Specialty.FRONTEND, "#0EA5E9", 7, "Turno tarde")
    );

    private static final String[][] DEMO_TEAMS = {
            {"Plataforma", "#1D63ED"},
            {"Checkout", "#6366F1"},
            {"Móvil", "#10B981"}
    };

    private record DemoUserSpec(String name, String displayName, String initials, String email,
                                TeamRole role, Specialty specialty, String color,
                                int weeklyResolved, String shift) {
    }

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final ProjectRepository projectRepository;
    private final TagRepository tagRepository;
    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;
    private final TicketAttachmentRepository attachmentRepository;
    private final AuditEntryRepository auditRepository;
    private final NotificationRepository notificationRepository;
    private final WikiArticleRepository wikiRepository;
    private final SystemSettingRepository settingRepository;
    private final JdbcTemplate jdbcTemplate;

    private LocalDateTime now;

    public DataInitializer(UserRepository userRepository, TeamRepository teamRepository,
                           ProjectRepository projectRepository,
                           TagRepository tagRepository, TicketRepository ticketRepository,
                           TicketCommentRepository commentRepository, TicketAttachmentRepository attachmentRepository,
                           AuditEntryRepository auditRepository, NotificationRepository notificationRepository,
                           WikiArticleRepository wikiRepository, SystemSettingRepository settingRepository,
                           JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.projectRepository = projectRepository;
        this.tagRepository = tagRepository;
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.attachmentRepository = attachmentRepository;
        this.auditRepository = auditRepository;
        this.notificationRepository = notificationRepository;
        this.wikiRepository = wikiRepository;
        this.settingRepository = settingRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(String... args) {
        now = LocalDateTime.now();

        ensureAvailabilityValuesAllowed();
        backfillPasswords();
        normalizeDemoUsers();
        ensureSingleAdmin();

        boolean alreadyMinimal = settingRepository.findBySettingKey(SEED_VERSION_KEY)
                .map(setting -> SEED_VERSION.equals(setting.getSettingValue()))
                .orElse(false);

        if (!alreadyMinimal) {
            cleanPreviousDemoData();
            if (userRepository.count() == 0) {
                seedUsers();
                ensureSingleAdmin();
            }
            seedBasicTickets();
            markSeedVersion();
        }

        // Estos tres pasos se ejecutan siempre: así una BD que ya tenía la versión
        // anterior recibe el quinto usuario, los equipos y sus asignaciones.
        ensureTeams();
        ensureMissingDemoUsers();
        ensureSingleAdmin();
        assignDemoTeams();
    }

    /**
     * Bases creadas con un CHECK antiguo rechazan WORKING. Se reconstruye el
     * constraint con los cuatro estados reales de Availability, sin borrar datos.
     */
    private void ensureAvailabilityValuesAllowed() {
        jdbcTemplate.execute("ALTER TABLE team_users DROP CONSTRAINT IF EXISTS team_users_availability_check");
        jdbcTemplate.update("""
                UPDATE team_users
                SET availability = CASE
                    WHEN upper(trim(availability)) IN ('FOCUS', 'IN_MEETING', 'MEETING', 'WORKING') THEN 'WORKING'
                    WHEN upper(trim(availability)) IN ('AWAY', 'BUSY') THEN 'BUSY'
                    WHEN upper(trim(availability)) IN ('AVAILABLE', 'OFFLINE') THEN upper(trim(availability))
                    ELSE 'AVAILABLE'
                END
                WHERE upper(trim(availability)) NOT IN ('AVAILABLE', 'WORKING', 'BUSY', 'OFFLINE')
                """);
        jdbcTemplate.execute("ALTER TABLE team_users ADD CONSTRAINT team_users_availability_check "
                + "CHECK (availability IN ('AVAILABLE', 'WORKING', 'BUSY', 'OFFLINE'))");
    }

    /** Elimina una sola vez los datos pesados de la demo anterior. */
    private void cleanPreviousDemoData() {
        List<Ticket> oldTickets = ticketRepository.findAll().stream()
                .filter(ticket -> ticket.getCode() != null && ticket.getCode().startsWith("INC-"))
                .toList();

        if (oldTickets.isEmpty()) {
            return;
        }

        Set<Long> oldTicketIds = new HashSet<>();
        for (Ticket ticket : oldTickets) {
            oldTicketIds.add(ticket.getId());
        }

        List<WikiArticle> wikiToDelete = wikiRepository.findAll().stream()
                .filter(article -> article.getLinkedTicket() != null
                        && oldTicketIds.contains(article.getLinkedTicket().getId()))
                .toList();
        wikiRepository.deleteAll(wikiToDelete);

        List<Notification> notificationsToDelete = notificationRepository.findAll().stream()
                .filter(notification -> notification.getLink() != null
                        && oldTicketIds.stream()
                        .anyMatch(id -> ("/tickets/" + id).equals(notification.getLink())))
                .toList();
        notificationRepository.deleteAll(notificationsToDelete);

        for (Ticket ticket : oldTickets) {
            commentRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId())
                    .forEach(commentRepository::delete);
            attachmentRepository.findByTicketIdOrderByUploadedAtAsc(ticket.getId())
                    .forEach(attachmentRepository::delete);
            auditRepository.findByTicketIdOrderByCreatedAtDesc(ticket.getId())
                    .forEach(auditRepository::delete);
            ticket.getTags().clear();
            ticket.setParentTicket(null);
            ticketRepository.save(ticket);
        }

        ticketRepository.deleteAll(oldTickets);
        ticketRepository.flush();

        Set<Long> usedProjectIds = new HashSet<>();
        Set<Long> usedTagIds = new HashSet<>();
        for (Ticket remaining : ticketRepository.findAll()) {
            if (remaining.getProject() != null) {
                usedProjectIds.add(remaining.getProject().getId());
            }
            remaining.getTags().forEach(tag -> usedTagIds.add(tag.getId()));
        }

        List<Project> obsoleteProjects = projectRepository.findAll().stream()
                .filter(project -> OLD_PROJECT_KEYS.contains(project.getProjectKey()))
                .filter(project -> !usedProjectIds.contains(project.getId()))
                .toList();
        projectRepository.deleteAll(obsoleteProjects);

        List<Tag> obsoleteTags = tagRepository.findAll().stream()
                .filter(tag -> OLD_TAGS.contains(tag.getName()))
                .filter(tag -> !usedTagIds.contains(tag.getId()))
                .toList();
        tagRepository.deleteAll(obsoleteTags);
    }

    private void seedBasicTickets() {
        if (ticketRepository.findByCodeIgnoreCase("INC-101").isPresent()
                && ticketRepository.findByCodeIgnoreCase("INC-102").isPresent()
                && ticketRepository.findByCodeIgnoreCase("INC-103").isPresent()) {
            return;
        }

        Project general = projectRepository.findByProjectKeyIgnoreCase("GENERAL")
                .orElseGet(() -> projectRepository.save(project(
                        "General", "GENERAL", "Proyecto único para pruebas básicas.", "#1D63ED", "layout")));

        List<User> users = userRepository.findAllByOrderByIdAsc();
        User valentina = userByEmailOrFallback(users, "valentina@devdesk.io", 0);
        User carlos = userByEmailOrFallback(users, "carlos@devdesk.io", 1);
        User andres = userByEmailOrFallback(users, "andres@devdesk.io", 2);
        User mariana = userByEmailOrFallback(users, "mariana@devdesk.io", 3);

        if (ticketRepository.findByCodeIgnoreCase("INC-101").isEmpty()) {
            ticket("INC-101", "Fallo al iniciar sesión",
                    "Al entrar con un usuario de prueba la pantalla queda en blanco y no redirige al panel.",
                    TicketType.BUG, Priority.HIGH, TicketStatus.BACKLOG,
                    general, carlos, valentina, mariana, null, 5);
        }

        if (ticketRepository.findByCodeIgnoreCase("INC-102").isEmpty()) {
            ticket("INC-102", "Timeout intermitente en el API de pagos",
                    "El endpoint POST /api/payments responde 504 de forma intermitente en las pruebas de carga.",
                    TicketType.PRODUCTION_INCIDENT, Priority.CRITICAL, TicketStatus.DEVELOPMENT,
                    general, andres, carlos, mariana, "FinPay", 3);
        }

        if (ticketRepository.findByCodeIgnoreCase("INC-103").isEmpty()) {
            ticket("INC-103", "Revisar contraste del panel",
                    "Algunos textos secundarios no cumplen el contraste mínimo en la vista de tickets.",
                    TicketType.TECH_TASK, Priority.MEDIUM, TicketStatus.REVIEW,
                    general, mariana, valentina, carlos, null, 8);
        }
    }

    private User userByEmailOrFallback(List<User> users, String email, int fallbackIndex) {
        return users.stream()
                .filter(user -> email.equalsIgnoreCase(user.getEmail()))
                .findFirst()
                .orElseGet(() -> users.get(Math.min(fallbackIndex, users.size() - 1)));
    }

    private void seedUsers() {
        DEMO_USERS.forEach(spec -> userRepository.save(user(spec)));
    }

    /** Crea solo los usuarios demo que falten; respeta los que ya existen. */
    private void ensureMissingDemoUsers() {
        for (DemoUserSpec spec : DEMO_USERS) {
            if (userRepository.findByEmailIgnoreCase(spec.email()).isEmpty()) {
                userRepository.save(user(spec));
            }
        }
    }

    private User user(DemoUserSpec spec) {
        User user = new User();
        user.setName(spec.name());
        user.setDisplayName(spec.displayName());
        user.setInitials(spec.initials());
        user.setEmail(spec.email());
        user.setPasswordHash(PasswordUtils.hash(PasswordUtils.DEMO_PASSWORD));
        user.setRole(spec.role());
        user.setSpecialty(spec.specialty());
        user.setAvailability(availabilityFor(spec.email()));
        user.setAvatarColor(spec.color());
        user.setWeeklyResolved(spec.weeklyResolved());
        user.setShift(spec.shift());
        user.setActive(true);
        user.setCreatedAt(now.minusMonths(8));
        return user;
    }

    private Availability availabilityFor(String email) {
        if ("carlos@devdesk.io".equalsIgnoreCase(email)) {
            return Availability.WORKING;
        }
        if ("andres@devdesk.io".equalsIgnoreCase(email)) {
            return Availability.BUSY;
        }
        return Availability.AVAILABLE;
    }

    /** Catálogo de equipos del demo. El administrador puede crear más en /admin. */
    private void ensureTeams() {
        for (String[] row : DEMO_TEAMS) {
            if (teamRepository.findByNameIgnoreCase(row[0]).isPresent()) {
                continue;
            }
            Team team = new Team();
            team.setName(row[0]);
            team.setColor(row[1]);
            team.setActive(true);
            teamRepository.save(team);
        }
    }

    /**
     * Asigna equipos solo a personas que todavía no tienen ninguno.
     * Así un restart no sobrescribe los cambios que el administrador haga después.
     */
    private void assignDemoTeams() {
        Map<String, List<String>> assignments = Map.of(
                "valentina@devdesk.io", List.of("Plataforma"),
                "carlos@devdesk.io", List.of("Plataforma", "Checkout"),
                "andres@devdesk.io", List.of("Plataforma", "Móvil"),
                "mariana@devdesk.io", List.of("Checkout", "Móvil"),
                "lucia@devdesk.io", List.of("Móvil", "Checkout")
        );

        for (Map.Entry<String, List<String>> entry : assignments.entrySet()) {
            User user = userRepository.findByEmailIgnoreCase(entry.getKey()).orElse(null);
            if (user == null || !user.getTeams().isEmpty()) {
                continue;
            }
            Set<Team> teams = new HashSet<>();
            for (String teamName : entry.getValue()) {
                teamRepository.findByNameIgnoreCase(teamName).ifPresent(teams::add);
            }
            user.setTeams(teams);
            userRepository.save(user);
        }
    }

    private Project project(String name, String key, String description, String color, String icon) {
        Project project = new Project();
        project.setName(name);
        project.setProjectKey(key);
        project.setDescription(description);
        project.setColor(color);
        project.setIcon(icon);
        project.setActive(true);
        project.setCreatedAt(now.minusMonths(8));
        return project;
    }

    private void ticket(String code, String title, String description, TicketType type, Priority priority,
                        TicketStatus status, Project project, User assignee, User reporter, User reviewer,
                        String client, int createdHoursAgo) {
        Ticket ticket = new Ticket();
        ticket.setCode(code);
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setType(type);
        ticket.setPriority(priority);
        ticket.setStatus(status);
        ticket.setProject(project);
        ticket.setAssignee(assignee);
        ticket.setReporter(reporter);
        ticket.setReviewer(reviewer);
        ticket.setClient(client);
        ticket.setBlocked(false);

        LocalDateTime createdAt = now.minusHours(createdHoursAgo);
        ticket.setCreatedAt(createdAt);
        ticket.setUpdatedAt(now.minusMinutes(10));
        ticket.setDueAt(createdAt.plusHours(priority.getDefaultSlaHours()));
        ticket.setTimeSpentMinutes(0);
        ticket.setTimeSpentSeconds(0);
        ticket.setReproductionSteps("1. Abrir la pantalla indicada.\n"
                + "2. Repetir la acción descrita en la descripción.\n"
                + "3. Revisar el resultado obtenido.");

        ticketRepository.save(ticket);
    }

    private void markSeedVersion() {
        SystemSetting setting = settingRepository.findBySettingKey(SEED_VERSION_KEY)
                .orElseGet(() -> new SystemSetting(SEED_VERSION_KEY, SEED_VERSION, "Versión de datos demo"));
        setting.setSettingValue(SEED_VERSION);
        setting.setLabel("Versión de datos demo");
        settingRepository.save(setting);
    }

    /** Actualiza las etiquetas viejas ("Dev 1", "D1") en bases de datos ya creadas. */
    private void normalizeDemoUsers() {
        String[][] names = {
                {"valentina@devdesk.io", "Dev 1", "Valentina", "D1", "VR"},
                {"carlos@devdesk.io", "Dev 2", "Carlos", "D2", "CM"},
                {"andres@devdesk.io", "Dev 3", "Andrés", "D3", "AS"},
                {"mariana@devdesk.io", "Dev 4", "Mariana", "D4", "MT"},
                {"lucia@devdesk.io", "Dev 5", "Lucía", "D5", "LH"}
        };

        for (String[] row : names) {
            User user = userRepository.findByEmailIgnoreCase(row[0]).orElse(null);
            if (user == null) {
                continue;
            }
            boolean changed = false;
            if (row[1].equals(user.getDisplayName())) {
                user.setDisplayName(row[2]);
                changed = true;
            }
            if (row[3].equals(user.getInitials())) {
                user.setInitials(row[4]);
                changed = true;
            }
            if (changed) {
                userRepository.save(user);
            }
        }
    }

    /** Bases creadas antes del login reciben la clave demo si no la tenían. */
    private void backfillPasswords() {
        for (User existing : userRepository.findAll()) {
            if (existing.getPasswordHash() == null || existing.getPasswordHash().isBlank()) {
                existing.setPasswordHash(PasswordUtils.hash(PasswordUtils.DEMO_PASSWORD));
                userRepository.save(existing);
            }
        }
    }

    /** Regla del producto: un único administrador (el usuario más antiguo). */
    private void ensureSingleAdmin() {
        List<User> users = userRepository.findAllByOrderByIdAsc();
        boolean foundAdmin = users.stream().anyMatch(user -> user.getRole() == TeamRole.ADMIN);
        if (foundAdmin || users.isEmpty()) {
            return;
        }
        User first = users.get(0);
        first.setRole(TeamRole.ADMIN);
        userRepository.save(first);
    }
}
