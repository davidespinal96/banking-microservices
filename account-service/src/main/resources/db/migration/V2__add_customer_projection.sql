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
