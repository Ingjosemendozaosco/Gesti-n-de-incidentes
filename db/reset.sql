-- ===========================================================================
-- DEV DESK · Script DESTRUCTIVO (opcional)
-- Borra TODAS las tablas y sus datos. No ejecutar en producción.
--
--   psql -U postgres -d devdesk -f db\reset.sql
--
-- Después vuelve a ejecutar db/schema.sql.
-- La app con ddl-auto=update también puede recrearlas sola, pero este script
-- deja un estado limpio y sin datos demo.
-- ===========================================================================

DROP TABLE IF EXISTS ticket_tags CASCADE;
DROP TABLE IF EXISTS ticket_comments CASCADE;
DROP TABLE IF EXISTS ticket_attachments CASCADE;
DROP TABLE IF EXISTS audit_entries CASCADE;
DROP TABLE IF EXISTS notifications CASCADE;
DROP TABLE IF EXISTS wiki_articles CASCADE;
DROP TABLE IF EXISTS tickets CASCADE;
DROP TABLE IF EXISTS tags CASCADE;
DROP TABLE IF EXISTS projects CASCADE;
DROP TABLE IF EXISTS team_users CASCADE;
DROP TABLE IF EXISTS system_settings CASCADE;
