-- ===========================================================================
-- DEV DESK · 2) Esquema completo de PostgreSQL
-- Ejecutar conectado a la base de datos devdesk:
--
--   psql -U postgres -d devdesk -f db\schema.sql
--
-- Idempotente: usa CREATE TABLE IF NOT EXISTS y CREATE INDEX IF NOT EXISTS.
-- Los nombres coinciden con las entidades JPA (@Table / @Column) y con
-- spring.jpa.hibernate.ddl-auto=update, así que Hibernate no creará duplicados.
-- ===========================================================================

-- ---------------------------------------------------------------------------
-- Equipo
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS team_users (
    id                 bigserial PRIMARY KEY,
    name               varchar(100) NOT NULL,
    display_name       varchar(40)  NOT NULL,
    initials           varchar(4)   NOT NULL,
    email              varchar(140) NOT NULL,
    password_hash      varchar(64),
    role               varchar(20)  NOT NULL,   -- ADMIN / DEVELOPER / QA
    specialty          varchar(20)  NOT NULL,   -- FRONTEND / BACKEND / DEVOPS / FULLSTACK
    availability       varchar(20)  NOT NULL DEFAULT 'AVAILABLE',
    avatar_color       varchar(10)  NOT NULL,
    weekly_resolved    integer      NOT NULL DEFAULT 0,
    shift              varchar(40),
    active             boolean      NOT NULL DEFAULT true,
    created_at         timestamp    NOT NULL DEFAULT now(),
    pref_sla           boolean      NOT NULL DEFAULT true,
    pref_mentions      boolean      NOT NULL DEFAULT true,
    pref_assignments   boolean      NOT NULL DEFAULT true,
    CONSTRAINT team_users_availability_check
        CHECK (availability IN ('AVAILABLE', 'WORKING', 'BUSY', 'OFFLINE'))
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_team_users_email ON team_users(email);

-- ---------------------------------------------------------------------------
-- Catálogos y configuración
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS projects (
    id           bigserial PRIMARY KEY,
    name         varchar(80)  NOT NULL,
    project_key  varchar(12)  NOT NULL,
    description  varchar(250),
    color        varchar(10)  NOT NULL,
    icon         varchar(30)  NOT NULL,
    active       boolean      NOT NULL DEFAULT true,
    created_at   timestamp    NOT NULL DEFAULT now(),
    CONSTRAINT ux_projects_project_key UNIQUE (project_key)
);

CREATE TABLE IF NOT EXISTS tags (
    id     bigserial PRIMARY KEY,
    name   varchar(40) NOT NULL,
    color  varchar(10) NOT NULL,
    CONSTRAINT ux_tags_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS system_settings (
    id            bigserial PRIMARY KEY,
    setting_key   varchar(80)  NOT NULL,
    setting_value varchar(300),
    label         varchar(120),
    CONSTRAINT ux_system_settings_key UNIQUE (setting_key)
);

-- ---------------------------------------------------------------------------
-- Tickets
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tickets (
    id                     bigserial PRIMARY KEY,
    code                   varchar(20)   NOT NULL,
    title                  varchar(200)  NOT NULL,
    description            varchar(5000) NOT NULL,
    reproduction_steps     varchar(6000),
    type                   varchar(30)   NOT NULL,
    priority               varchar(20)   NOT NULL,
    status                 varchar(20)   NOT NULL,
    blocked                boolean       NOT NULL DEFAULT false,
    project_id             bigint        NOT NULL REFERENCES projects(id),
    assignee_id            bigint        REFERENCES team_users(id),
    reporter_id            bigint        NOT NULL REFERENCES team_users(id),
    reviewer_id            bigint        REFERENCES team_users(id),
    client                 varchar(120),
    created_at             timestamp     NOT NULL DEFAULT now(),
    updated_at             timestamp     NOT NULL DEFAULT now(),
    due_at                 timestamp,
    resolved_at            timestamp,
    time_spent_minutes     integer       NOT NULL DEFAULT 0,
    time_tracking_start_at timestamp,
    time_tracking_end_at   timestamp,
    time_tracking_by_id    bigint        REFERENCES team_users(id),

    -- Contexto Git / PR y trabajo "Pro"
    branch_name            varchar(120),
    commit_summary         varchar(240),
    pull_request_url       varchar(255),
    pull_request_state     varchar(40),
    preview_url            varchar(255),
    repository_url         varchar(255),  -- URL del repo GitHub (nuevo campo)
    os_info                varchar(80),
    browser_info           varchar(80),
    device_info            varchar(80),
    resolution_info        varchar(80),
    console_errors         varchar(2000),
    dod_tested             boolean       NOT NULL DEFAULT false,
    dod_reviewed           boolean       NOT NULL DEFAULT false,
    dod_documented         boolean       NOT NULL DEFAULT false,
    duplicate_count        integer       NOT NULL DEFAULT 0,
    impact_summary         varchar(160),
    parent_ticket_id       bigint        REFERENCES tickets(id),
    public_token           varchar(64),

    CONSTRAINT ux_tickets_code UNIQUE (code),
    CONSTRAINT ux_tickets_public_token UNIQUE (public_token)
);

CREATE TABLE IF NOT EXISTS ticket_tags (
    ticket_id bigint NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    tag_id    bigint NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (ticket_id, tag_id)
);

CREATE TABLE IF NOT EXISTS ticket_comments (
    id          bigserial PRIMARY KEY,
    ticket_id   bigint        NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    author_id   bigint        NOT NULL REFERENCES team_users(id),
    body        varchar(8000) NOT NULL,
    visibility  varchar(20)   NOT NULL DEFAULT 'PUBLIC',
    created_at  timestamp     NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS ticket_attachments (
    id            bigserial PRIMARY KEY,
    ticket_id     bigint       NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    original_name varchar(255) NOT NULL,
    stored_name   varchar(255) NOT NULL,
    content_type  varchar(120),
    size_bytes    bigint       NOT NULL DEFAULT 0,
    uploaded_at   timestamp    NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS audit_entries (
    id         bigserial PRIMARY KEY,
    ticket_id  bigint       NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    actor_id   bigint       NOT NULL REFERENCES team_users(id),
    action     varchar(120) NOT NULL,
    detail     varchar(200),
    created_at timestamp    NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------------
-- Notificaciones y wiki
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id           bigserial PRIMARY KEY,
    recipient_id bigint       NOT NULL REFERENCES team_users(id),
    actor_id     bigint       REFERENCES team_users(id),
    type         varchar(20)  NOT NULL,
    message      varchar(300) NOT NULL,
    link         varchar(200),
    "read"       boolean      NOT NULL DEFAULT false,
    created_at   timestamp    NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS wiki_articles (
    id         bigserial PRIMARY KEY,
    slug       varchar(180)  NOT NULL,
    title      varchar(220)  NOT NULL,
    summary    varchar(600)  NOT NULL,
    content    varchar(15000) NOT NULL,
    type       varchar(20)   NOT NULL,
    category   varchar(60)   NOT NULL,
    ticket_id  bigint        REFERENCES tickets(id),
    author_id  bigint        NOT NULL REFERENCES team_users(id),
    views      integer       NOT NULL DEFAULT 0,
    created_at timestamp     NOT NULL DEFAULT now(),
    updated_at timestamp     NOT NULL DEFAULT now(),
    CONSTRAINT ux_wiki_articles_slug UNIQUE (slug)
);

-- ---------------------------------------------------------------------------
-- Índices de consulta frecuente
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_tickets_project    ON tickets(project_id);
CREATE INDEX IF NOT EXISTS idx_tickets_assignee   ON tickets(assignee_id);
CREATE INDEX IF NOT EXISTS idx_tickets_reporter   ON tickets(reporter_id);
CREATE INDEX IF NOT EXISTS idx_tickets_status     ON tickets(status);
CREATE INDEX IF NOT EXISTS idx_tickets_priority   ON tickets(priority);
CREATE INDEX IF NOT EXISTS idx_tickets_due_at     ON tickets(due_at);
CREATE INDEX IF NOT EXISTS idx_tickets_updated_at ON tickets(updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_tickets_parent     ON tickets(parent_ticket_id);

CREATE INDEX IF NOT EXISTS idx_comments_ticket    ON ticket_comments(ticket_id);
CREATE INDEX IF NOT EXISTS idx_attachments_ticket ON ticket_attachments(ticket_id);
CREATE INDEX IF NOT EXISTS idx_audit_ticket       ON audit_entries(ticket_id);
CREATE INDEX IF NOT EXISTS idx_audit_created      ON audit_entries(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications(recipient_id, "read");
CREATE INDEX IF NOT EXISTS idx_wiki_ticket        ON wiki_articles(ticket_id);
CREATE INDEX IF NOT EXISTS idx_wiki_type          ON wiki_articles(type);
