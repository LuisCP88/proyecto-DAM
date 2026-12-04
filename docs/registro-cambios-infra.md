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

### 6. Conflicto de versiones de Flyway (detectado al compilar)

**Problema:** el pom traía el override `<flyway.version>9.22.3</flyway.version>`, que forzaba TODAS las dependencias de Flyway a la 9.22.3 — incluida `flyway-database-postgresql`, que no existía hasta Flyway 10. Resultado: `BUILD FAILURE — Could not find artifact flyway-database-postgresql:jar:9.22.3`.

**Corrección:** eliminado el override; se usa el Flyway 10.x que gestiona Spring Boot 3.3, y el plugin de Maven se fija a 10.10.0 (la misma versión gestionada). Todo el stack Flyway queda alineado.

**Archivo:** `backend/pom.xml`

### 7. CSRF bloqueaba todos los POST de la API (detectado al probar la API)

**Problema:** el proyecto incluía `spring-boot-starter-security` pero ninguna clase de configuración, así que se aplicaba la config por defecto, pensada para aplicaciones web con formularios: protección CSRF activa, que devolvía 401 a cualquier `POST` (el alta de clientes era imposible; los GET sí pasaban). Detectado en la verificación: `GET /api/v1/clientes` → 200, `POST /api/v1/clientes` → 401.

**Corrección:** nueva clase `config/SecurityConfig.java`: API REST sin estado con HTTP Basic, CSRF desactivado (decisión documentada en la propia clase: no hay sesiones de navegador, el cliente es la SPA React), Swagger/OpenAPI abierto para consulta del contrato y el resto de la API autenticada. Los roles completos y JWT quedan diferidos (proporcionalidad, ADR-001).

**Archivo:** `backend/src/main/java/com/softworld/mvp/config/SecurityConfig.java` (nuevo)

### 8. El alta de clientes era imposible por validación (detectado al probar la API)

**Problema:** la entidad `Cliente` tenía `@NotBlank` sobre `idUnico`, pero ese campo **lo genera el sistema** durante el alta (RF-01) y el cliente nunca lo envía. La validación rechazaba cualquier alta con 400 antes de llegar al servicio. Detectado en la verificación: todo POST con datos válidos devolvía 400.

**Corrección:** eliminado el `@NotBlank` de `idUnico` (se conservan las restricciones de base de datos y el `@Size`), con comentario en el código explicando por qué. Nota: esto toca una clase del backend de Álvaro, pero bloqueaba el criterio de aceptación de RF-01; queda documentado aquí y es revisable en la PR.

**Archivo:** `backend/src/main/java/com/softworld/mvp/model/Cliente.java`

### 9. Aviso menor: dialecto de Hibernate explícito

**Problema:** `application.yml` fijaba `hibernate.dialect: PostgreSQLDialect`, que Hibernate 6.5 marca como innecesario (lo autodetecta y emite un WARN en cada arranque).

**Corrección:** eliminada la propiedad.

**Archivo:** `backend/src/main/resources/application.yml`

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

---

## Verificación ejecutable (4 de diciembre de 2026)

Verificado en local con JDK 21 (Temurin 21.0.13.1), Maven 3.10.2 y Docker 29.9.2, tras levantar PostgreSQL 15 con `docker compose up -d`:

1. `mvn verify` → **BUILD SUCCESS** (compilación y empaquetado del JAR).
2. Arranque del JAR → Flyway conecta a PostgreSQL 15.20, crea `flyway_schema_history` y **aplica la migración V1** (`Migrating schema "public" to version "1 - initial schema"`).
3. Pruebas de la API con datos sintéticos:
   - `POST /api/v1/clientes` con datos válidos → **201**, devuelve `idUnico: "CLI-20261204-0001"` generado por el sistema y `usuarioModificacion` registrado (RF-01, NFR-01).
   - `POST` con el mismo NIF → **409** con aviso de duplicado y los datos del cliente existente (RF-04).
   - `GET /api/v1/clientes/CLI-20261204-0001` → **200** con la ficha (RF-02).
   - `POST` sin nombre → **400** (validación de entrada).
4. El backend se detuvo tras la verificación; la base de datos se retira con `docker compose down` (y `down -v` para dejarla limpia).

Nota de entorno: en Windows el plugin `docker compose` no se detectaba en el CLI; se copió `docker-compose.exe` a `%USERPROFILE%\.docker\cli-plugins` y funciona con normalidad.
