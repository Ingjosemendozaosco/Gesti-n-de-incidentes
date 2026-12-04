package com.example.demo.web;

import com.example.demo.auth.service.AuthService;
import com.example.demo.team.entity.User;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.dto.AuditView;
import com.example.demo.ticket.dto.TicketCardView;
import com.example.demo.ticket.entity.AuditEntry;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.mapper.TicketMapper;
import com.example.demo.ticket.repository.AuditEntryRepository;
import com.example.demo.ticket.repository.TicketRepository;
import com.example.demo.ticket.service.TicketService;
import com.example.demo.shared.util.TimeUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Páginas internas de apoyo: actividad personal, auditoría global, plantillas
 * de ticket y exportación. Todas reutilizan los datos ya existentes en el sistema.
 */
@Controller
public class InternalPagesController {

    private static final List<TicketTemplate> TEMPLATES = List.of(
            new TicketTemplate(
                    "Incidente de producción",
                    "Caída o degradación que afecta a usuarios reales en producción.",
                    "incidentes", "PRODUCTION_INCIDENT", "CRITICAL", 4,
                    "Incidente de producción: ",
                    """
                    **Impacto**
                    - [Ej. Checkout caído para el 30% de usuarios en producción]
                    - [Ej. Sin impacto en el entorno de prueba]

                    **Inicio y alcance**
                    - Detectado: [Ej. 2026-11-22 09:14, reportado por soporte]
                    - Servicios o módulos: [Ej. api-checkout, web-store]
                    - Último cambio: [Ej. despliegue v2.14.3 a las 08:50]

                    **Evidencia**
                    - Error o código: [Ej. HTTP 503 en /api/checkout/confirm]
                    - Logs: [Ej. trace-id 8f3c... o enlace a Grafana]
                    - Métricas: [Ej. error rate 18%, p95 4.2s, tráfico estable]

                    **Mitigación aplicada**
                    - [Ej. rollback a v2.14.2 a las 09:22; error rate bajó a 0.4%]
                    - [Ej. sin workaround, requiere corrección]
                    """,
                    """
                    1. Abrir [Ej. https://tienda.example/checkout]
                    2. Seleccionar [Ej. carrito con 2 artículos]
                    3. Confirmar pago y observar [Ej. HTTP 503 en la respuesta]
                    """,
                    List.of("produccion", "incidente", "impacto-usuarios"),
                    List.of("Usuarios afectados", "Hora de inicio", "Logs y errores", "Workaround"),
                    List.of("Impacto", "Inicio y alcance", "Evidencia", "Mitigación"),
                    "alert"),

            new TicketTemplate(
                    "Caída o lentitud de API / Base de datos",
                    "Timeouts, latencia alta o saturación de consultas en servicios críticos.",
                    "incidentes", "PRODUCTION_INCIDENT", "CRITICAL", 4,
                    "Caída/lentitud de API o BD: ",
                    """
                    **Impacto**
                    - [Ej. /api/orders con p95 de 6s y timeout en el 12% de llamadas]
                    - [Ej. consulta lenta bloqueando escrituras en la tabla orders]

                    **Inicio y alcance**
                    - Detectado: [Ej. 10:05, tras pico de tráfico]
                    - Entorno o región: [Ej. producción, eu-west-1]
                    - Cambios recientes: [Ej. migración 014 pendiente de índice]

                    **Evidencia**
                    - Endpoint o consulta: [Ej. POST /api/orders o SELECT ... FROM orders WHERE status = ?]
                    - Métricas: [Ej. p50 800ms, p95 6.4s, error rate 12%, CPU BD 92%]
                    - Logs o traces: [Ej. trace-id, slow query log, panel de Grafana]
                    - Conexiones: [Ej. pool al 100%, 8 consultas bloqueadas]

                    **Mitigación aplicada**
                    - [Ej. reinicio del pool; la latencia volvió a 700ms]
                    - [Ej. rate limit temporal a 20 rps por cliente]
                    """,
                    """
                    1. Ejecutar [Ej. curl -w '%{time_total}' /api/orders]
                    2. Repetir con [Ej. 50 peticiones concurrentes]
                    3. Observar [Ej. p95 superior a 5s o HTTP 504]
                    """,
                    List.of("api", "base-de-datos", "performance", "produccion"),
                    List.of("Endpoint o consulta", "Latencia y error rate", "Logs y traces", "Ventana de inicio"),
                    List.of("Impacto", "Inicio y alcance", "Evidencia", "Mitigación"),
                    "database"),

            new TicketTemplate(
                    "Incidente de seguridad o permisos",
                    "Acceso indebido, fuga de datos o permisos mal aplicados. Requiere contención inmediata.",
                    "incidentes", "PRODUCTION_INCIDENT", "CRITICAL", 2,
                    "Incidente de seguridad: ",
                    """
                    **Impacto y exposición**
                    - [Ej. usuario con rol USER pudo ver facturas de otro cliente]
                    - [Ej. token válido después de revocar el acceso]

                    **Inicio y alcance**
                    - Detectado: [Ej. 11:40, reporte del cliente]
                    - Período probable: [Ej. 2026-11-20 a 2026-11-22]
                    - Sistemas implicados: [Ej. /api/invoices, servicio de autenticación]

                    **Evidencia**
                    - Cuenta y rol: [Ej. userId 482, rol USER, tenant A]
                    - Request o cabeceras: [Ej. GET /api/invoices/9912 con JWT del tenant A]
                    - Auditoría: [Ej. 14 accesos indebidos registrados]
                    - Permisos configurados: [Ej. política invoice:read sin filtro de tenant]

                    **Contención y cumplimiento**
                    - [Ej. token revocado y endpoint desactivado a las 11:52]
                    - [Ej. se notificó al equipo de seguridad y al cliente afectado]
                    """,
                    """
                    1. Iniciar sesión con [Ej. usuario de prueba con rol USER]
                    2. Solicitar [Ej. GET /api/invoices/9912 de otro tenant]
                    3. Observar [Ej. datos devueltos cuando debería responder 403]
                    """,
                    List.of("seguridad", "permisos", "auth", "produccion"),
                    List.of("Recurso expuesto", "Cuentas implicadas", "Roles y permisos", "Contención"),
                    List.of("Impacto", "Inicio y alcance", "Evidencia", "Contención"),
                    "shield"),

            new TicketTemplate(
                    "Bug funcional",
                    "Una función no hace lo esperado en el entorno reportado.",
                    "bugs", "BUG", "HIGH", 24,
                    "Error funcional en ",
                    """
                    **Comportamiento esperado**
                    - [Ej. al guardar el perfil se conserva el número de teléfono]

                    **Comportamiento real**
                    - [Ej. el campo vuelve vacío después de recargar]

                    **Entorno y datos**
                    - Navegador o cliente: [Ej. Chrome 131, app móvil 3.2.1]
                    - Entorno: [Ej. staging, datos de prueba]
                    - Usuario o rol: [Ej. QA con rol USER]
                    - Frecuencia: [Ej. 3 de 3 intentos]

                    **Impacto**
                    - [Ej. bloquea la edición de perfil en producción]
                    - [Ej. solo ocurre con cuentas sin avatar]

                    **Criterio de aceptación**
                    - [Ej. el teléfono persiste tras recargar y se refleja en /api/users/me]
                    """,
                    """
                    1. Abrir [Ej. /profile con un usuario de prueba]
                    2. Cambiar [Ej. teléfono a 600123456]
                    3. Guardar y recargar; observar [Ej. el campo vuelve vacío]
                    """,
                    List.of("bug", "funcional", "qa"),
                    List.of("Esperado vs real", "Entorno", "Frecuencia", "Datos de prueba"),
                    List.of("Comportamiento", "Entorno", "Impacto", "Criterio de aceptación"),
                    "bug"),

            new TicketTemplate(
                    "Regresión tras despliegue",
                    "Algo que funcionaba se rompió después de una versión o cambio reciente.",
                    "bugs", "BUG", "HIGH", 12,
                    "Regresión tras despliegue: ",
                    """
                    **Cambio introducido**
                    - Versión anterior: [Ej. v2.14.2]
                    - Versión actual: [Ej. v2.14.3, desplegada el 22/11 a las 08:50]
                    - Commit o PR: [Ej. PR #482 "refactor de carrito"]

                    **Funcionalidad afectada**
                    - [Ej. el botón "Pagar" no responde en Chrome]
                    - Funcionaba antes: [Ej. sí, en v2.14.2 con el mismo navegador]

                    **Evidencia**
                    - Prueba fallida: [Ej. E2E checkout.spec.ts, paso 3]
                    - Error en consola o logs: [Ej. TypeError: cart.total is undefined]
                    - Entorno: [Ej. producción y staging]

                    **Contención**
                    - [Ej. rollback a v2.14.2 a las 09:15; el botón vuelve a responder]
                    - [Ej. feature flag desactivada hasta nueva versión]
                    """,
                    """
                    1. Abrir [Ej. v2.14.3 en staging]
                    2. Seguir el flujo [Ej. carrito → pagar]
                    3. Observar [Ej. botón inactivo y error en consola]
                    4. Repetir en v2.14.2 para confirmar la regresión
                    """,
                    List.of("regresion", "despliegue", "hotfix"),
                    List.of("Versión anterior y nueva", "Funcionalidad afectada", "Prueba fallida", "Rollback"),
                    List.of("Cambio", "Funcionalidad", "Evidencia", "Contención"),
                    "refresh"),

            new TicketTemplate(
                    "Bug visual / UI / Responsivo",
                    "Solapamientos, cortes o desalineación en pantallas y tamaños concretos.",
                    "bugs", "BUG", "MEDIUM", 48,
                    "Bug visual en ",
                    """
                    **Pantalla o componente**
                    - [Ej. modal de pago en la vista de carrito]

                    **Entorno visual**
                    - Viewport o dispositivo: [Ej. 375x812, iPhone 12; también 1280x800]
                    - Navegador y zoom: [Ej. Safari 17, zoom 100%]
                    - Tema o idioma: [Ej. modo claro, español]

                    **Resultado visual**
                    - Actual: [Ej. el botón queda cortado y el texto se solapa]
                    - Esperado: [Ej. botón completo y alineado al grid de 8px]
                    - Captura: [Ej. adjunta captura o enlace al diseño en Figma]

                    **Impacto**
                    - [Ej. el CTA de pago no es visible en móvil]
                    """,
                    """
                    1. Abrir [Ej. /checkout con viewport 375x812]
                    2. Desplazarse a [Ej. la sección de resumen]
                    3. Observar [Ej. solapamiento del botón "Pagar"]
                    """,
                    List.of("ui", "frontend", "responsive", "css"),
                    List.of("Pantalla o componente", "Viewport y navegador", "Captura", "Resultado esperado"),
                    List.of("Componente", "Entorno visual", "Resultado", "Impacto"),
                    "layout"),

            new TicketTemplate(
                    "Mejora / nueva funcionalidad",
                    "Cambios de producto que aportan valor o eliminan fricción al equipo.",
                    "mejoras", "IMPROVEMENT", "MEDIUM", 72,
                    "Mejora solicitada: ",
                    """
                    **Necesidad que resuelve**
                    - [Ej. soporte pierde 10 min por ticket buscando el plan del cliente]
                    - [Ej. los usuarios piden exportar su historial]

                    **Propuesta**
                    - [Ej. mostrar el plan activo en la cabecera del ticket]
                    - [Ej. agregar el botón "Exportar CSV" en /cuenta/historial]

                    **Casos de uso**
                    - [Ej. el agente ve el plan sin cambiar de pestaña]
                    - [Ej. el usuario descarga sus últimos 12 meses]

                    **Criterios de aceptación**
                    - [Ej. el plan se actualiza en menos de 1s al cambiar de cliente]
                    - [Ej. el CSV respeta permisos y registra auditoría]

                    **Módulos implicados**
                    - [Ej. ticket-detail, billing-api, ui-header]
                    """,
                    """
                    1. Entrar en [Ej. /tickets/INC-102]
                    2. Verificar [Ej. el badge del plan del cliente]
                    3. Cambiar de cliente y confirmar [Ej. el badge se actualiza]
                    """,
                    List.of("mejora", "producto", "ux"),
                    List.of("Necesidad", "Casos de uso", "Criterios de aceptación", "Módulos implicados"),
                    List.of("Necesidad", "Propuesta", "Criterios de aceptación", "Módulos"),
                    "sparkles"),

            new TicketTemplate(
                    "Tarea técnica / Refactorización",
                    "Deuda técnica, rendimiento o cambios internos sin impacto funcional visible.",
                    "tareas", "TECH_TASK", "MEDIUM", 72,
                    "Tarea técnica: ",
                    """
                    **Objetivo**
                    - [Ej. eliminar consultas N+1 en el listado de tickets]
                    - [Ej. migrar notificaciones a un servicio dedicado]

                    **Alcance**
                    - Archivos o módulos: [Ej. TicketRepository, TicketMapper, dashboard]
                    - Fuera de alcance: [Ej. cambios de UI o contratos públicos]

                    **Riesgos y dependencias**
                    - [Ej. requiere coordinar con QA por cambios en consultas]
                    - [Ej. depende de la migración 015 en producción]

                    **Criterios de aceptación**
                    - [Ej. p95 del listado baja de 800ms a 200ms con 10.000 tickets]
                    - [Ej. tests actualizados y cobertura sin regresión]
                    - [Ej. sin cambios funcionales visibles]
                    """,
                    """
                    1. Ejecutar [Ej. benchmark actual del endpoint]
                    2. Aplicar [Ej. el cambio propuesto]
                    3. Verificar [Ej. p95 y que la salida sea idéntica]
                    """,
                    List.of("refactor", "deuda-tecnica", "backend"),
                    List.of("Objetivo técnico", "Alcance", "Riesgos", "Criterios de aceptación"),
                    List.of("Objetivo", "Alcance", "Riesgos", "Criterios"),
                    "wrench"),

            new TicketTemplate(
                    "Despliegue / Configuración / Migración",
                    "Cambios controlados de entorno, versión o esquema con plan de rollback.",
                    "tareas", "TECH_TASK", "HIGH", 24,
                    "Despliegue / configuración: ",
                    """
                    **Cambio a aplicar**
                    - Versión o commit: [Ej. v2.15.0, commit 9ab12f]
                    - Tipo: [Ej. migración de BD, variable de entorno o despliegue]
                    - Configuración: [Ej. NEW_FEATURE_FLAG=true, timeout de 30s a 45s]

                    **Entorno y ventana**
                    - Entorno: [Ej. producción, región eu-west-1]
                    - Ventana: [Ej. 2026-11-23 02:00–02:30]
                    - Impacto esperado: [Ej. 2 min de indisponibilidad controlada]

                    **Plan y rollback**
                    - Pasos previos: [Ej. backup de orders, validar migración en staging]
                    - Rollback: [Ej. redeploy de v2.14.3 y reversión de la migración 015]
                    - Responsable: [Ej. DevOps de turno]

                    **Verificación posterior**
                    - [Ej. healthcheck 200 en /actuator/health]
                    - [Ej. error rate inferior al 1% durante 15 min]
                    """,
                    """
                    1. Ejecutar [Ej. migración 015 en staging]
                    2. Desplegar [Ej. v2.15.0 en producción]
                    3. Verificar [Ej. healthcheck y métricas]
                    4. Si falla, aplicar [Ej. rollback a v2.14.3]
                    """,
                    List.of("despliegue", "configuracion", "migracion", "devops"),
                    List.of("Versión y cambio", "Entorno y ventana", "Rollback", "Verificación"),
                    List.of("Cambio", "Entorno", "Rollback", "Verificación"),
                    "cloud")
    );

    private final AuditEntryRepository auditEntryRepository;
    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final TicketService ticketService;
    private final UserService userService;
    private final AuthService authService;

    public InternalPagesController(AuditEntryRepository auditEntryRepository,
                                   TicketRepository ticketRepository,
                                   TicketMapper ticketMapper,
                                   TicketService ticketService,
                                   UserService userService,
                                   AuthService authService) {
        this.auditEntryRepository = auditEntryRepository;
        this.ticketRepository = ticketRepository;
        this.ticketMapper = ticketMapper;
        this.ticketService = ticketService;
        this.userService = userService;
        this.authService = authService;
    }

    /** Mi actividad / Mi tiempo: auditoría propia y tiempo registrado en mis tickets. */
    @Transactional(readOnly = true)
    @GetMapping("/actividad")
    public String myActivity(Model model) {
        User current = userService.currentUser();
        List<AuditEntry> entries = auditEntryRepository.findTop40ByActorIdOrderByCreatedAtDesc(current.getId());
        List<Ticket> mine = ticketRepository.findByAssigneeIdOrderByUpdatedAtDesc(current.getId());

        long totalSeconds = mine.stream().mapToLong(Ticket::getTotalSpentSeconds).sum();
        long totalMinutes = totalSeconds / 60;
        long active = mine.stream().filter(t -> t.getStatus() != null && t.getStatus().isActive()).count();
        long resolved = mine.stream().filter(t -> t.getStatus() != null && !t.getStatus().isActive()).count();

        model.addAttribute("activities", entries.stream().map(ticketMapper::toAudit).toList());
        model.addAttribute("myTickets", mine);
        model.addAttribute("totalMinutes", totalMinutes);
        model.addAttribute("totalSeconds", totalSeconds);
        model.addAttribute("totalTimeLabel", TimeUtils.preciseDurationLabel(totalSeconds));
        model.addAttribute("activeCount", active);
        model.addAttribute("resolvedCount", resolved);
        model.addAttribute("runningTickets", mine.stream().filter(t -> t.getTimeTrackingStartAt() != null).count());
        return "internal/activity";
    }

    /** Auditoría global, restringida al administrador. */
    @Transactional(readOnly = true)
    @GetMapping("/auditoria")
    public String audit(Model model) {
        if (!authService.isAdmin()) {
            return "redirect:/dashboard?denied=1";
        }
        List<AuditView> activities = auditEntryRepository.findTop60ByOrderByCreatedAtDesc()
                .stream().map(ticketMapper::toAudit).toList();
        model.addAttribute("activities", activities);
        return "internal/audit";
    }

    /** Catálogo de plantillas: metadatos reales, filtros y contadores dinámicos. */
    @GetMapping("/plantillas")
    public String templates(Model model) {
        model.addAttribute("templates", TEMPLATES);
        model.addAttribute("templateCount", TEMPLATES.size());
        model.addAttribute("templateTypeCount", TEMPLATES.stream()
                .map(TicketTemplate::getType).distinct().count());
        model.addAttribute("templateCategories", templateCategoryCounts());
        Map<String, String> labels = new LinkedHashMap<>();
        labels.put("all", "Todas");
        labels.put("incidentes", "Incidentes");
        labels.put("bugs", "Bugs");
        labels.put("mejoras", "Mejoras");
        labels.put("tareas", "Tareas técnicas");
        model.addAttribute("templateCategoryLabels", labels);
        return "internal/templates";
    }

    private Map<String, Long> templateCategoryCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("all", (long) TEMPLATES.size());
        counts.put("incidentes", TEMPLATES.stream().filter(t -> "incidentes".equals(t.getCategory())).count());
        counts.put("bugs", TEMPLATES.stream().filter(t -> "bugs".equals(t.getCategory())).count());
        counts.put("mejoras", TEMPLATES.stream().filter(t -> "mejoras".equals(t.getCategory())).count());
        counts.put("tareas", TEMPLATES.stream().filter(t -> "tareas".equals(t.getCategory())).count());
        return counts;
    }

    /** Centro de exportación: resumen de lo que se puede descargar en CSV. */
    @GetMapping("/exportar")
    public String exportCenter(Model model) {
        if (!authService.isAdmin()) {
            return "redirect:/dashboard?denied=1";
        }
        List<TicketCardView> tickets = ticketService.filter("all", null, null, null, null, null);
        model.addAttribute("ticketCount", tickets.size());
        model.addAttribute("openCount", ticketService.countOpen());
        model.addAttribute("resolvedCount", ticketService.countResolved());
        return "internal/export";
    }

    /** Descarga real de todos los tickets en CSV (lectura, sin modificar datos). */
    @GetMapping(value = "/exportar/tickets.csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> downloadTicketsCsv() {
        if (!authService.isAdmin()) {
            return ResponseEntity.status(403).build();
        }
        List<String> lines = new ArrayList<>();
        lines.add(String.join(",", new String[]{"Código", "Título", "Proyecto", "Tipo", "Prioridad",
                "Estado", "Responsable", "SLA", "Actualizado"}));
        for (TicketCardView ticket : ticketService.filter("all", null, null, null, null, null)) {
            lines.add(String.join(",", new String[]{
                    csv(ticket.getCode()), csv(ticket.getTitle()), csv(ticket.getProjectName()),
                    csv(ticket.getTypeLabel()), csv(ticket.getPriorityLabel()), csv(ticket.getStatusLabel()),
                    csv(ticket.getAssigneeName()), csv(ticket.getSlaState()), csv(ticket.getUpdatedLabel())
            }));
        }
        String content = "\ufeff" + String.join("\r\n", lines);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDispositionFormData("attachment", "devdesk-tickets.csv");
        return ResponseEntity.ok().headers(headers).body(content.getBytes(StandardCharsets.UTF_8));
    }

    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /** Plantilla completa: precarga real del formulario y datos visibles en la tarjeta. */
    public static class TicketTemplate {
        private final String name;
        private final String description;
        private final String category;
        private final String type;
        private final String priority;
        private final int slaHours;
        private final String title;
        private final String body;
        private final String steps;
        private final List<String> tags;
        private final List<String> dataPoints;
        private final List<String> sections;
        private final String icon;

        public TicketTemplate(String name, String description, String category, String type,
                              String priority, int slaHours, String title, String body, String steps,
                              List<String> tags, List<String> dataPoints, List<String> sections,
                              String icon) {
            this.name = name;
            this.description = description;
            this.category = category;
            this.type = type;
            this.priority = priority;
            this.slaHours = slaHours;
            this.title = title;
            this.body = body;
            this.steps = steps;
            this.tags = tags;
            this.dataPoints = dataPoints;
            this.sections = sections;
            this.icon = icon;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
        public String getType() { return type; }
        public String getPriority() { return priority; }
        public int getSlaHours() { return slaHours; }
        public String getTitle() { return title; }
        public String getBody() { return body; }
        public String getSteps() { return steps; }
        public List<String> getTags() { return tags; }
        public List<String> getDataPoints() { return dataPoints; }
        public List<String> getSections() { return sections; }
        public String getIcon() { return icon; }

        public String getCategoryLabel() {
            return switch (category) {
                case "incidentes" -> "Incidentes";
                case "bugs" -> "Bugs";
                case "mejoras" -> "Mejoras";
                case "tareas" -> "Tareas técnicas";
                default -> category;
            };
        }

        public String getTypeLabel() {
            return switch (type) {
                case "PRODUCTION_INCIDENT" -> "Incidente";
                case "BUG" -> "Bug";
                case "IMPROVEMENT" -> "Mejora";
                case "TECH_TASK" -> "Tarea técnica";
                default -> type;
            };
        }

        public String getPriorityLabel() {
            return switch (priority) {
                case "CRITICAL" -> "Crítica";
                case "HIGH" -> "Alta";
                case "MEDIUM" -> "Media";
                case "LOW" -> "Baja";
                default -> priority;
            };
        }

        public String getSlaLabel() { return "SLA " + slaHours + "h"; }
        public String getTagsText() { return String.join(", ", tags); }
        public String getSectionsText() { return String.join(" · ", sections); }
        public String getPointsText() { return String.join(" · ", dataPoints); }

        /** Texto plano usado por el buscador rápido de /plantillas. */
        public String getSearchText() {
            return String.join(" ", name, description, getCategoryLabel(), getTypeLabel(),
                    getPriorityLabel(), getTagsText(), getSectionsText()).toLowerCase(java.util.Locale.ROOT);
        }

        public String getTone() {
            return switch (category) {
                case "incidentes" -> "red";
                case "bugs" -> "amber";
                case "mejoras" -> "indigo";
                case "tareas" -> "blue";
                default -> "blue";
            };
        }
    }
}
