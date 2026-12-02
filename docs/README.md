# Documentación técnica — SoftWorld MVP

Esta carpeta contiene las decisiones de arquitectura (ADR), evidencias del proceso y documentación del vertical slice.

## Estructura sugerida

| Archivo | Contenido |
|---------|-----------|
| `ADR-001-stack.md` | Decisión de stack: Java 21 + Spring Boot 3 + JPA + PostgreSQL + Flyway |
| `ADR-002-seguridad.md` | Seguridad NFR-01: usuarios en BD, roles, JWT diferido |
| `README-API.md` | Documentación del contrato OpenAPI /api/v1 |
| `DoD-checklist.md` | Definition of Done aplicada a cada historia |

## Reglas del equipo (UT3)

- Documentación como parte del producto (apartado 10 de UT3).
- Cada decisión relevante queda registrada en un ADR con contexto, alternativas, decisión y consecuencias.
- Las decisiones dejan de vivir en el chat.

## Evidencias para UT4

- Capturas del tablero de tareas (GitHub Projects o equivalente).
- Historial de revisiones de Pull Requests.
- Informe de pruebas del pipeline (apartado 7 de UT3).
