-- ===========================================================================
-- DEV DESK · 1) Preparación de PostgreSQL
-- Ejecutar UNA sola vez con un usuario administrador (normalmente postgres):
--
--   "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -f db\setup-postgres.sql
--
-- Después ajusta usuario/contraseña en src/main/resources/application.properties
-- o define las variables de entorno DB_URL / DB_USERNAME / DB_PASSWORD.
--
-- ORDEN DE SCRIPTS
--   1) setup-postgres.sql .... base de datos, rol y permisos
--   2) schema.sql ............ tablas, llaves e índices
--   3) migrations/001_*.sql .. columnas nuevas (solo bases antiguas; es idempotente)
--   4) verify.sql ............ comprobación (opcional)
--
-- Los datos de demostración los carga DataInitializer al arrancar la app
-- cuando la tabla team_users está vacía. NO hace falta un seed.sql.
-- ===========================================================================

-- 1) Base de datos de la aplicación (idempotente)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'devdesk') THEN
        CREATE DATABASE devdesk WITH ENCODING 'UTF8' TEMPLATE template0;
    END IF;
END
$$;

-- 2) Usuario dedicado (opcional pero recomendado)
--    Cambia 'CAMBIA_ESTA_CLAVE' por una contraseña real.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'devdesk') THEN
        CREATE ROLE devdesk WITH LOGIN PASSWORD 'CAMBIA_ESTA_CLAVE';
    END IF;
END
$$;

GRANT ALL PRIVILEGES ON DATABASE devdesk TO devdesk;

-- 3) Permisos sobre el esquema public (PostgreSQL 15+)
\connect devdesk
GRANT ALL ON SCHEMA public TO devdesk;
ALTER SCHEMA public OWNER TO devdesk;
