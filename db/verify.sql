-- ===========================================================================
-- DEV DESK · 4) Verificación de la base de datos (solo lectura)
--
--   psql -U postgres -d devdesk -f db\verify.sql
-- ===========================================================================

\echo '--- Tablas del esquema public ---'
SELECT tablename AS tabla
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY tablename;

\echo '--- Columnas de tickets (debe incluir repository_url) ---'
SELECT ordinal_position AS pos, column_name AS columna, data_type AS tipo, is_nullable AS nullable
FROM information_schema.columns
WHERE table_schema = 'public' AND table_name = 'tickets'
ORDER BY ordinal_position;

\echo '--- Columnas nuevas de team_users ---'
SELECT column_name AS columna, data_type AS tipo, column_default AS valor_por_defecto
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name = 'team_users'
  AND column_name IN ('password_hash', 'availability', 'pref_sla', 'pref_mentions', 'pref_assignments')
ORDER BY column_name;

\echo '--- Llaves foráneas ---'
SELECT tc.table_name AS tabla, tc.constraint_name AS restriccion,
       ccu.table_name AS referencia
FROM information_schema.table_constraints tc
JOIN information_schema.constraint_column_usage ccu
  ON ccu.constraint_name = tc.constraint_name
WHERE tc.constraint_type = 'FOREIGN KEY' AND tc.table_schema = 'public'
ORDER BY tc.table_name, tc.constraint_name;

\echo '--- Conteo de filas ---'
SELECT 'team_users' AS tabla, count(*) AS filas FROM team_users
UNION ALL SELECT 'projects', count(*) FROM projects
UNION ALL SELECT 'tags', count(*) FROM tags
UNION ALL SELECT 'tickets', count(*) FROM tickets
UNION ALL SELECT 'ticket_comments', count(*) FROM ticket_comments
UNION ALL SELECT 'ticket_attachments', count(*) FROM ticket_attachments
UNION ALL SELECT 'audit_entries', count(*) FROM audit_entries
UNION ALL SELECT 'notifications', count(*) FROM notifications
UNION ALL SELECT 'wiki_articles', count(*) FROM wiki_articles
UNION ALL SELECT 'system_settings', count(*) FROM system_settings
ORDER BY tabla;

\echo '--- Configuración del sistema ---'
SELECT setting_key AS clave, setting_value AS valor, label AS etiqueta
FROM system_settings
ORDER BY setting_key;
