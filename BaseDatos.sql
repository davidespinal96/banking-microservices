-- Script maestro para ejecutar con psql contra las dos bases independientes.
-- customer-service: psql -h localhost -p 5433 -U customer -d customer_db -v customer_schema=1 -f BaseDatos.sql
-- account-service:  psql -h localhost -p 5434 -U account  -d account_db  -v account_schema=1  -f BaseDatos.sql
-- La primera conexión puede ser a cualquiera de las dos bases; cada sección hace \connect a su destino.
-- Las contraseñas se solicitan interactivamente. En Docker Compose Flyway crea este esquema automáticamente;
-- no ejecutar el script manualmente sobre una base ya migrada.

\set ON_ERROR_STOP on

\if :{?customer_schema}
\if :{?customer_database}
\else
\set customer_database customer_db
\endif
\if :{?customer_user}
\else
\set customer_user customer
\endif
\if :{?customer_host}
\else
\set customer_host localhost
\endif
\if :{?customer_port}
\else
\set customer_port 5433
\endif
\connect :customer_database :customer_user :customer_host :customer_port
BEGIN;
CREATE TABLE personas (
    persona_id UUID PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    genero VARCHAR(40) NOT NULL,
    edad INTEGER NOT NULL CHECK (edad BETWEEN 0 AND 150),
    identificacion VARCHAR(40) NOT NULL UNIQUE,
    direccion VARCHAR(240) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    telefono VARCHAR(30) NOT NULL
);
CREATE TABLE clientes (
    persona_id UUID PRIMARY KEY REFERENCES personas(persona_id) ON DELETE CASCADE,
    cliente_id VARCHAR(40) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(100) NOT NULL,
    estado BOOLEAN NOT NULL
);
CREATE TABLE outbox_events (
    event_id UUID PRIMARY KEY,
    routing_key VARCHAR(80) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    published_at TIMESTAMP WITH TIME ZONE,
    attempts INTEGER NOT NULL DEFAULT 0,
    last_error VARCHAR(1000)
);
CREATE INDEX ix_outbox_pending ON outbox_events(published_at, created_at);
COMMIT;
\endif

\if :{?account_schema}
\if :{?account_database}
\else
\set account_database account_db
\endif
\if :{?account_user}
\else
\set account_user account
\endif
\if :{?account_host}
\else
\set account_host localhost
\endif
\if :{?account_port}
\else
\set account_port 5434
\endif
\connect :account_database :account_user :account_host :account_port
BEGIN;
CREATE TABLE cuentas (
    cuenta_id UUID PRIMARY KEY,
    numero_cuenta VARCHAR(30) NOT NULL UNIQUE,
    tipo_cuenta VARCHAR(20) NOT NULL CHECK (tipo_cuenta IN ('AHORROS', 'CORRIENTE')),
    saldo_inicial NUMERIC(19,2) NOT NULL CHECK (saldo_inicial >= 0),
    saldo_actual NUMERIC(19,2) NOT NULL CHECK (saldo_actual >= 0),
    estado BOOLEAN NOT NULL,
    cliente_id VARCHAR(40) NOT NULL
);
CREATE TABLE movimientos (
    movimiento_id UUID PRIMARY KEY,
    fecha TIMESTAMP WITH TIME ZONE NOT NULL,
    tipo_movimiento VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN ('DEPOSITO', 'RETIRO')),
    valor NUMERIC(19,2) NOT NULL CHECK (valor <> 0),
    saldo NUMERIC(19,2) NOT NULL CHECK (saldo >= 0),
    cuenta_id UUID NOT NULL REFERENCES cuentas(cuenta_id),
    CONSTRAINT ck_movimiento_signo_tipo CHECK ((tipo_movimiento = 'DEPOSITO' AND valor > 0) OR (tipo_movimiento = 'RETIRO' AND valor < 0))
);
CREATE INDEX ix_movimientos_cuenta_fecha ON movimientos(cuenta_id, fecha, movimiento_id);
CREATE TABLE cliente_proyecciones (
    cliente_id VARCHAR(40) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    identificacion VARCHAR(40) NOT NULL,
    estado BOOLEAN NOT NULL,
    version BIGINT NOT NULL,
    actualizado_en TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE TABLE eventos_cliente_procesados (
    event_id UUID PRIMARY KEY,
    procesado_en TIMESTAMP WITH TIME ZONE NOT NULL
);
COMMIT;
\endif
