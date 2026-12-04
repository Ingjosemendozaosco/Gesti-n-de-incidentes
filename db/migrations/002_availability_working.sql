-- ===========================================================================
-- DEV DESK · Migración idempotente para BASES YA EXISTENTES
-- Ejecutar conectado a devdesk:
--
--   psql -U postgres -d devdesk -f db\migrations\002_availability_working.sql
--
-- Algunas bases tenían un CHECK antiguo que no incluía WORKING y, además,
-- estados heredados (FOCUS, IN_MEETING, AWAY...). Se normalizan antes de
-- recrear la restricción para que ADD CONSTRAINT no falle.
-- La aplicación aplica la misma corrección en DataInitializer al arrancar.
-- ===========================================================================

-- 0) Opcional: ver qué valores tiene actualmente la base
-- SELECT availability, count(*) FROM team_users GROUP BY availability ORDER BY 1;

ALTER TABLE team_users DROP CONSTRAINT IF EXISTS team_users_availability_check;

UPDATE team_users
SET availability = CASE
    WHEN upper(trim(availability)) IN ('FOCUS', 'IN_MEETING', 'MEETING', 'WORKING') THEN 'WORKING'
    WHEN upper(trim(availability)) IN ('AWAY', 'BUSY') THEN 'BUSY'
    WHEN upper(trim(availability)) IN ('AVAILABLE', 'OFFLINE') THEN upper(trim(availability))
    ELSE 'AVAILABLE'
END
WHERE upper(trim(availability)) NOT IN ('AVAILABLE', 'WORKING', 'BUSY', 'OFFLINE');

ALTER TABLE team_users
    ADD CONSTRAINT team_users_availability_check
    CHECK (availability IN ('AVAILABLE', 'WORKING', 'BUSY', 'OFFLINE'));
