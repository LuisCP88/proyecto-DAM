# ADR-001 — Selección de stack tecnológico para el backend

**Estado:** Aceptado  
**Autor:** Álvaro Martinez Godoy (coordinación UT3)  
**Fecha:** 2 de diciembre de 2026

## Contexto y problema

El grupo debe elegir el stack para el backend del MVP «Cliente único multicanal».  
La propuesta de Álvaro era Spring Boot + JDBC directo, pero UT2 advierte que JDBC a pelo genera deuda técnica
evitable y contradice la exigencia de build reproducible y rollback de datos de UT3.

## Decisión

Se adopta la **Opción A aprobada por el grupo**: Java 21 + Spring Boot 3 + Spring Data JPA + PostgreSQL + Flyway.

## Alternativas consideradas

| Opción | Ventajas | Inconvenientes | Decisión |
|--------|----------|----------------|----------|
| Spring Boot + Spring Data JPA + Flyway | Migraciones versionadas, menor deuda, build reproducible, encaja con UT2/UT3 | Curva de aprendizaje ligera si el equipo no conoce JPA | ✅ Aceptada |
| Spring Boot + JDBC directo | Control total del SQL | Genera deuda técnica criticada en UT2; no aprovecha JPA para auditoría | ❌ Rechazada |
| jOOQ | SQL explícito y type-safe | Sobre-ingeniería para el slice; curva más pronunciada | ⏳ Posible evolución |

## Conseguencias

- **Positivas:** Esquema versionado con Flyway (resuelve DEP-17 de UT3), entidades trazables para auditoría (NFR-01), pruebas de contrato en CI (UT4).
- **Negativas:** Dependencia de Hibernate; ajuste de consultas nativas si el rendimiento lo requiere en UT4.
- **Riesgos:** Ninguno identificado para el alcance del slice (HU-01/HU-02).

## Relación con entregas

- **UT1:** Implementa RF-01, RF-04, RF-02 y NFR-01 del MVP.
- **UT2:** Evita deuda técnica (JPA + migraciones), accesibilidad desde el primer commit (medida P5).
- **UT3:** El desarrollo sigue el flujo TO BE (ramas cortas, PR con revisor, DoD).
- **UT4:** El slice alimenta directamente el apartado 12 (prototipo y vertical slice).
