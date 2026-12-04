# Scripts SQL de DEV DESK

Todos los scripts están en esta carpeta y son **idempotentes** (se pueden volver a ejecutar sin duplicar nada), excepto `reset.sql` que es destructivo.

## Orden de ejecución

```powershell
# 1) Crear base de datos, rol y permisos (como postgres)
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -f db\setup-postgres.sql

# 2) Crear todas las tablas, llaves foráneas, únicas e índices
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d devdesk -f db\schema.sql

# 3) Solo si la base de datos ya existía de una versión anterior
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d devdesk -f db\migrations\001_pro_features.sql

# 4) Solo si la base venía con un CHECK de disponibilidad antiguo
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d devdesk -f db\migrations\002_availability_working.sql

# 5) Opcional: comprobar que quedó todo bien
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d devdesk -f db\verify.sql
```

También puedes ejecutarlos desde pgAdmin abriendo cada archivo y pulsando *Execute/Refresh*.

## Archivos

| Archivo | Para qué sirve |
|---|---|
| `setup-postgres.sql` | Crea la BD `devdesk`, el rol opcional `devdesk` y da permisos sobre `public`. |
| `schema.sql` | Esquema completo: 11 tablas (10 entidades + `ticket_tags`), FKs, únicos e índices. Coincide con las entidades JPA. |
| `migrations/001_pro_features.sql` | Agrega columnas nuevas a una BD antigua: `repository_url`, DoD, duplicados, Git/PR, cronómetro, preferencias y token público. |
| `migrations/002_availability_working.sql` | Normaliza estados heredados (`FOCUS`, `IN_MEETING`, `AWAY`) y reconstruye `team_users_availability_check` con los cuatro estados reales. |
| `verify.sql` | Consultas de solo lectura para revisar tablas, columnas, FKs y conteos. |
| `reset.sql` | **Borra todas las tablas.** Solo para empezar de cero. |

## Datos de demostración

**No hay `seed.sql`**, y eso es intencional: `DataInitializer.java` carga solo 4 usuarios, 1 proyecto genérico y 3 tickets básicos la primera vez que arranca la aplicación (cuando `team_users` está vacía). Si la base de datos venía de la demo anterior (tickets `INC-101` a `INC-128`), la limpia una sola vez y la reemplaza por ese conjunto mínimo. No crea comentarios, adjuntos, notificaciones ni artículos de wiki.

Usuario demo: `valentina@devdesk.io` · contraseña `devdesk123`.

## Conexión

`src/main/resources/application.properties` usa por defecto:

- URL: `jdbc:postgresql://localhost:5432/devdesk`
- Usuario: `postgres`
- Contraseña: `jose21`

Se pueden sobrescribir con las variables de entorno `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

> Hibernate mantiene `spring.jpa.hibernate.ddl-auto=update`, así que la aplicación también crea/ajusta columnas sola. Además, `DataInitializer` repara automáticamente el `CHECK` antiguo de disponibilidad antes de sembrar datos; los scripts sirven para tener el esquema documentado, versionado y reproducible sin depender de Hibernate.
