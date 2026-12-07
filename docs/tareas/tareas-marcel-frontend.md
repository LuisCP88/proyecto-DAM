# Guía de arranque — Frontend (Marcel)

**Rama sugerida:** `feature/frontend-login-alta` (cuando la base esté en `main`, pasar a `feature/HU-xx` por tarea).

## Objetivo del slice

Dos pantallas que demuestren el flujo completo del MVP sobre la API de Álvaro:

1. **Login** sencillo (NFR-01): usuario/contraseña contra el backend (de momento `admin`/`admin` en local) y selector de rol (administración, comercial, soporte).
2. **Alta de cliente** (RF-01/RF-04): formulario que llama a `POST /api/v1/clientes`. Si el backend responde **409**, mostrar el aviso de duplicado con los datos del cliente existente y un botón de confirmación explícita (ese es el criterio de aceptación, no un alert genérico).
3. **Consulta** (RF-02): tabla o buscador por ID único (`GET /api/v1/clientes/{idUnico}`) y listado (`GET /api/v1/clientes`).

## Base existente

`frontend/` ya tiene Vite + React 18 con `App.jsx` y `main.jsx`. Comandos:

```bash
cd frontend
npm install
npm run dev        # desarrollo (Vite, puerto 5173 por defecto)
npm run build      # build de producción (lo corre también el CI)
```

## Reglas obligatorias (de nuestras propias entregas)

- **Accesibilidad WCAG 2.1 AA desde el primer commit** (medida P5 de UT2, bloqueo en pipeline de UT3): navegación completa con teclado, foco visible, `label` asociado a cada campo, contraste AA, mensajes de error asociados al campo (`aria-describedby`).
- **Contrato versionado**: llamar solo a rutas bajo `/api/v1`. La especificación está en Swagger: `http://localhost:8080/api/v1/swagger-ui.html` (RF-07).
- **Datos sintéticos** siempre; nunca datos reales ni en capturas (RGPD, UT3).
- Proxy de Vite a `http://localhost:8080` para evitar CORS en desarrollo (añadir en `vite.config.js`).

## Criterio de aceptación del slice (DoD, UT3)

- Flujo completo operable solo con teclado.
- El aviso de duplicado muestra el cliente existente y exige confirmación.
- `npm run build` en verde.
- Capturas del flujo (login → alta → duplicado → consulta) para las evidencias de UT4 apartado 12.

## No hacer aún

Gestión completa de roles en UI, modo offline, PWA, internacionalización. Todo eso va después de UT4.
