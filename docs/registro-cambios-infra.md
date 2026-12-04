# Registro de cambios de infraestructura

**Autor:** Luis Miguel Cabrera Polo · **Rama:** `feature/infra-luis` · **Fecha:** 4 de diciembre de 2026

Este documento explica qué se corrigió en la rama `feature/infra-luis` y por qué, para que todo el equipo pueda revisarlo antes de la pull request. Ningún cambio toca la lógica de negocio del backend (territorio de Álvaro) ni el frontend (territorio de Marcel).

---

## Correcciones aplicadas

### 1. `application.yml` con bloque `spring:` duplicado (fallo crítico)

**Problema:** el archivo tenía dos bloques `spring:` separados (el primero con datasource/jpa/flyway, el segundo con `security`). En YAML una clave raíz duplicada hace que el segundo bloque machaque al primero: la aplicación arrancaría sin configuración de base de datos ni de Flyway, o fallaría al parsear.

**Corrección:** un solo bloque `spring:` que integra datasource, JPA, Flyway y security.

**Archivo:** `backend/src/main/resources/application.yml`

### 2. Flyway no encontraba la migración V1 (fallo crítico)

**Problema:** la configuración apuntaba a `classpath:db/migration`, pero el archivo `V1__initial_schema.sql` estaba en `database/flyway/` en la raíz del repo, fuera del classpath. Resultado: la tabla `clientes` nunca se creaba y la app fallaba al validar el esquema (`ddl-auto: validate`).

**Corrección:** movido con `git mv` (conserva el historial) a `backend/src/main/resources/db/migration/V1__initial_schema.sql`, la ubicación estándar de Flyway en Spring Boot.

**Archivos:** `database/flyway/V1__initial_schema.sql` → `backend/src/main/resources/db/migration/V1__initial_schema.sql`

### 3. Credenciales en texto plano en el repositorio

**Problema:** `admin/admin` y la contraseña de PostgreSQL estaban escritas directamente en `application.yml`. Esto contradice el apartado 9.3 de nuestra UT3 (los secretos no viven en el repositorio).

**Corrección:** todos los valores sensibles pasan a variables de entorno (`${DB_PASSWORD:...}`, `${APP_PASSWORD:...}`…). Los valores por defecto solo sirven para desarrollo local y están documentados en el README. En CI y en cualquier entorno serio se inyectan por entorno.

**Archivo:** `backend/src/main/resources/application.yml`

### 4. El CI referenciaba `./mvnw`, que no existe en el repo

**Problema:** el pipeline ejecutaba `./mvnw -B verify`, pero el wrapper de Maven no está subido. Toda ejecución del CI habría fallado en el primer paso.

**Corrección:** el job usa el Maven preinstalado del runner (`mvn -B verify -f backend/pom.xml`). Si más adelante añadimos el wrapper, se puede volver a `./mvnw`.

**Archivo:** `.github/workflows/ci.yml`

### 5. Falta el módulo `flyway-database-postgresql`

**Problema:** Spring Boot 3.3 gestiona Flyway 10, que desde la versión 10.0 exige un módulo aparte para cada base de datos. Sin `flyway-database-postgresql`, las migraciones contra PostgreSQL fallan en tiempo de ejecución.

**Corrección:** añadida la dependencia en `backend/pom.xml` (versión gestionada por Spring Boot).

**Archivo:** `backend/pom.xml`

---

## Mejoras añadidas

- **`docker-compose.yml`** (raíz): PostgreSQL 15 con healthcheck y volumen persistente. Cualquiera puede levantar la BD local con `docker compose up -d`, y `docker compose down -v` deja el entorno limpio (coherente con la retirada de entornos de UT2/UT3).
- **CI ampliado:** se dispara en todas las ramas `feature/**` (antes solo en `feature/HU-*`, así que en nuestras ramas personales no corría), nuevo job de frontend (install + build con Node 20), `workflow_dispatch` para ejecución manual y publicación de artefactos (informes de tests y build del frontend).
- **README raíz** (estaba vacío): estructura del repo, requisitos, arranque rápido, tabla de variables de entorno y flujo de trabajo.
- **`docs/tareas/`**: guías de arranque para Marcel (frontend) y David (docs/pruebas).

## Hallazgos detectados (NO corregidos: territorio de otro compañero)

- **RF-04 parcial:** el criterio de aceptación de UT1 pide aviso de duplicado al coincidir **NIF o nombre**, pero `ClienteService.altaCliente()` solo comprueba el NIF (el repositorio ya tiene `existsByNombreContainingIgnoreCase` sin usar). → Propuesta para Álvaro: decidir si el aviso por nombre entra en esta iteración o se documenta como mejora.
- **Generación de `id_unico`:** `generarIdUnico()` usa `count() + 1`, que puede colisionar con altas concurrentes. Aceptable para el slice, pero conviene una secuencia de BD en el MVP. → Propuesta para Álvaro.
- **Indentación** menor en `ClienteService` (línea de firma de `altaCliente`). → Se corrige en la próxima revisión de esa clase.

## Verificación

Los cambios se han revisado de forma estática (YAML unificado, rutas comprobadas, dependencias contra la documentación de Spring Boot 3.3/Flyway 10). En el equipo local no hay JDK/Maven/Docker instalados, así que la verificación ejecutable la da el propio pipeline: al subir la rama, el CI corre migraciones reales contra PostgreSQL y los tests. Si algo falla, el fallo queda registrado en el log de Actions y se corrige en la misma rama antes de la PR.
