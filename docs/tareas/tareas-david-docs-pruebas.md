# Guía de arranque — Documentación y pruebas (David)

**Rama sugerida:** `feature/docs-pruebas` (cuando la base esté en `main`, pasar a `feature/HU-xx` por tarea).

## Objetivo del slice

Que el repositorio demuestre por sí mismo lo que nuestras entregas prometen: documentación como parte del producto (UT3 apartado 10) y calidad incorporada (UT3 apartado 7).

## Tareas

### 1. Documentación (owner: tú)

- **README por módulo**: `backend/README.md` (cómo arrancar, endpoints, variables de entorno) y `frontend/README.md` (scripts, estructura de componentes). El README raíz ya está (lo hizo Luis).
- **Revisar ADR-001** (`docs/ADR-001-stack.md`): verificar que sigue la plantilla de nuestra UT3 (contexto, alternativas, decisión, consecuencias, fecha de revisión). Si le falta algo, completarlo.
- **Contrato API**: exportar el OpenAPI de `/api/v1/openapi.json` a `docs/api/` cada vez que cambie el contrato (evidencia para RF-07 y UT4 apartado 8).
- **Registro de decisiones**: cualquier decisión nueva (por ejemplo el tratamiento del aviso de duplicado por nombre, ver `docs/registro-cambios-infra.md`) se documenta como ADR-002 en adelante.

### 2. Pruebas (owner: tú, con apoyo de Álvaro)

Crear `backend/src/test/java/com/softworld/mvp/` con:

| Prueba | Qué verifica | Requisito |
|---|---|---|
| `ClienteServiceTest` | Alta correcta genera ID único; duplicado por NIF devuelve aviso sin crear | RF-01, RF-04 |
| `ClienteControllerTest` (`@WebMvcTest`) | 201 con cliente válido, 400 con datos inválidos, 409 con duplicado | RF-01, RF-04, contrato |
| Test de integración (`@SpringBootTest`) | La app arranca con Flyway y la tabla `clientes` existe | Migraciones, CI |

Los tests de integración necesitan PostgreSQL: en local con `docker compose up -d` y en CI ya corre solo (el job levanta el servicio). Los resultados se publican como artefacto `informes-pruebas-backend` en GitHub Actions.

### 3. Evidencias para UT4

- Captura del pipeline en verde (Actions).
- Informe de tests como artefacto descargado.
- Estas evidencias alimentan directamente el apartado 12 de UT4 (demo de caso normal y excepción) y la matriz de trazabilidad del apartado 11.

## Reglas obligatorias

- Documentación actualizada **en la misma PR** que el cambio de código (DoD de UT3).
- Commits: `docs(HU-01): ...` o `test(HU-01): ...`.
- Datos de prueba siempre sintéticos (RGPD).
