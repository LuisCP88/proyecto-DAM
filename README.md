# Proyecto DAM — MVP «Cliente único multicanal»

Proyecto intermodular DAM · Caso SoftWorld Solutions S.L. (datos ficticios)

Vertical slice del MVP definido en UT1: alta de cliente con identificador único (RF-01), aviso de duplicados (RF-04) y consulta de ficha (RF-02), construido siguiendo las reglas del flujo TO BE de UT3.

## Estructura del repositorio

```
├── backend/            Spring Boot 3 + Spring Data JPA + Flyway + OpenAPI
├── frontend/           React 18 + Vite
├── docs/               ADR, registro de cambios y guías del equipo
└── docker-compose.yml  PostgreSQL 15 para desarrollo local
```

## Requisitos

- JDK 21 (Temurin — el mismo que usa el pipeline de CI)
- Maven 3.10+ (o usar el Maven del IDE)
- Node.js 20+
- Docker (para la base de datos local)

### Instalación del entorno en Windows

**JDK 21 (Eclipse Temurin):** descarga el instalador `.msi` desde https://adoptium.net/temurin/releases/?version=21 (Version: 21 LTS · Windows · x64 · JDK). Durante la instalación marca **Add to PATH** y **Set JAVA_HOME variable**. No hace falta desinstalar otras versiones de Java: conviven sin problema. Verifica en un PowerShell nuevo:

```powershell
java --version    # debe mostrar 21 (Temurin)
```

**Maven:** descarga `apache-maven-3.10.2-bin.zip` desde https://maven.apache.org/download.cgi y descomprímelo en una ruta sin espacios, por ejemplo `C:\tools\apache-maven-3.10.2`. Luego, en *Variables de entorno*:

1. Crea la variable de usuario `MAVEN_HOME` con valor `C:\tools\apache-maven-3.10.2`.
2. Añade `%MAVEN_HOME%\bin` al `Path` de usuario.

Verifica en un PowerShell nuevo:

```powershell
mvn --version     # debe mostrar Apache Maven 3.10.x y Java version: 21
```

> Si usas IntelliJ IDEA puedes saltarte Maven (lo lleva integrado) y descargar el JDK 21 desde *Project Structure → SDK → Add JDK → Download*.

**Comprobación final del entorno** (PowerShell nuevo, los tres deben responder):

```powershell
java --version
mvn --version
docker --version
```

## Arranque rápido

```bash
# 1. Levantar la base de datos
docker compose up -d

# 2. Backend (aplica las migraciones Flyway al arrancar)
mvn spring-boot:run -f backend/pom.xml
# API:        http://localhost:8080/api/v1/clientes
# Swagger UI: http://localhost:8080/api/v1/swagger-ui.html
# Login local: admin / admin (solo desarrollo)

# 3. Frontend
cd frontend
npm install
npm run dev
```

## Variables de entorno

Las credenciales no se guardan en el código (UT3, apartado 9.3). Estas son las variables con sus valores por defecto de desarrollo local:

| Variable | Uso | Valor local por defecto |
|---|---|---|
| `DB_URL` | Conexión a PostgreSQL | `jdbc:postgresql://localhost:5432/softworld_mvp` |
| `DB_USER` | Usuario de BD | `softworld` |
| `DB_PASSWORD` | Contraseña de BD | `softworld` |
| `APP_USER` / `APP_PASSWORD` | Login del backend | `admin` / `admin` |
| `SERVER_PORT` | Puerto del backend | `8080` |

## Flujo de trabajo (UT3)

- Ramas cortas por tarea: `feature/HU-xx-descripcion` (vida máxima 3 días).
- Commits con referencia a la historia: `feat(HU-01): ...`.
- Toda integración en `main` pasa por pull request con un revisor distinto del autor.
- El pipeline CI (GitHub Actions) corre en cada push a ramas `feature/**` y en cada PR: build del backend, migraciones Flyway contra PostgreSQL real, tests y build del frontend.

## Documentación

- `docs/ADR-001-stack.md` — decisión de stack técnico.
- `docs/registro-cambios-infra.md` — registro de correcciones de infraestructura (qué se cambió y por qué).
- `docs/tareas/` — guías de trabajo por persona.
