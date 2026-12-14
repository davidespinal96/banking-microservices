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
