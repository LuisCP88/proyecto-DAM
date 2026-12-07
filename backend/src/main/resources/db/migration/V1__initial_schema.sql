-- ============================================
-- Flyway V1 — Esquema inicial del MVP
-- SoftWorld Solutions S.L. (datos ficticios)
-- ============================================

CREATE TABLE IF NOT EXISTS clientes (
    id                 BIGSERIAL      PRIMARY KEY,
    id_unico           VARCHAR(20)    NOT NULL UNIQUE,
    nif                VARCHAR(15)    NOT NULL UNIQUE,
    nombre             VARCHAR(100)   NOT NULL,
    apellidos          VARCHAR(100),
    email              VARCHAR(100),
    telefono           VARCHAR(20),
    estado             VARCHAR(20)    NOT NULL DEFAULT 'ACTIVO',
    fecha_alta         TIMESTAMP      NOT NULL DEFAULT now(),
    fecha_modificacion TIMESTAMP,
    usuario_modificacion VARCHAR(50)
);

CREATE INDEX IF NOT EXISTS idx_clientes_nif ON clientes(nif);
CREATE INDEX IF NOT EXISTS idx_clientes_id_unico ON clientes(id_unico);

-- Comentarios para documentación del esquema
COMMENT ON TABLE clientes IS 'Ficha única de cliente del MVP «Cliente único multicanal».';
COMMENT ON COLUMN clientes.id_unico IS 'Identificador único generado por el sistema (RF-01).';
COMMENT ON COLUMN clientes.nif IS 'NIF del cliente; usado para detección de duplicados (RF-04).';
