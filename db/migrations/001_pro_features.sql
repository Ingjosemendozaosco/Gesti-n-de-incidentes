-- ===========================================================================
-- DEV DESK · 3) Migración idempotente para BASES YA EXISTENTES
-- Ejecutar conectado a devdesk:
--
--   psql -U postgres -d devdesk -f db\migrations\001_pro_features.sql
--
-- Agrega las columnas incorporadas en las últimas versiones (login, timer,
-- Git/PR, DoD, duplicados, repositorio GitHub, preferencias de notificación).
-- Es seguro ejecutarlo varias veces: usa ADD COLUMN IF NOT EXISTS.
-- Si la BD se creó con db/schema.sql, este script no hace nada.
-- ===========================================================================

-- Usuario: login, disponibilidad y preferencias
ALTER TABLE team_users ADD COLUMN IF NOT EXISTS password_hash varchar(64);
ALTER TABLE team_users ADD COLUMN IF NOT EXISTS availability varchar(20) DEFAULT 'AVAILABLE';
ALTER TABLE team_users ADD COLUMN IF NOT EXISTS pref_sla boolean DEFAULT true;
ALTER TABLE team_users ADD COLUMN IF NOT EXISTS pref_mentions boolean DEFAULT true;
ALTER TABLE team_users ADD COLUMN IF NOT EXISTS pref_assignments boolean DEFAULT true;

-- Tickets: cronómetro
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS time_tracking_start_at timestamp;
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS time_tracking_end_at timestamp;
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS time_tracking_by_id bigint REFERENCES team_users(id);

-- Tickets: contexto Git / PR / preview
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS branch_name varchar(120);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS commit_summary varchar(240);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS pull_request_url varchar(255);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS pull_request_state varchar(40);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS preview_url varchar(255);

-- Tickets: repositorio GitHub (abre en otra pestaña desde el ticket)
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS repository_url varchar(255);

-- Tickets: contexto técnico y trabajo "Pro"
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS os_info varchar(80);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS browser_info varchar(80);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS device_info varchar(80);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS resolution_info varchar(80);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS console_errors varchar(2000);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS dod_tested boolean DEFAULT false;
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS dod_reviewed boolean DEFAULT false;
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS dod_documented boolean DEFAULT false;
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS duplicate_count integer DEFAULT 0;
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS impact_summary varchar(160);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS parent_ticket_id bigint REFERENCES tickets(id);
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS public_token varchar(64);

-- No dejar nulos en columnas que la aplicación espera con valor
UPDATE tickets SET dod_tested = false WHERE dod_tested IS NULL;
UPDATE tickets SET dod_reviewed = false WHERE dod_reviewed IS NULL;
UPDATE tickets SET dod_documented = false WHERE dod_documented IS NULL;
UPDATE tickets SET duplicate_count = 0 WHERE duplicate_count IS NULL;
UPDATE tickets SET time_spent_minutes = 0 WHERE time_spent_minutes IS NULL;
UPDATE team_users SET pref_sla = true WHERE pref_sla IS NULL;
UPDATE team_users SET pref_mentions = true WHERE pref_mentions IS NULL;
UPDATE team_users SET pref_assignments = true WHERE pref_assignments IS NULL;

-- Índices que acompañan a las columnas nuevas
CREATE INDEX IF NOT EXISTS idx_tickets_parent ON tickets(parent_ticket_id);
CREATE UNIQUE INDEX IF NOT EXISTS ux_tickets_public_token ON tickets(public_token) WHERE public_token IS NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS ux_team_users_email ON team_users(email);
