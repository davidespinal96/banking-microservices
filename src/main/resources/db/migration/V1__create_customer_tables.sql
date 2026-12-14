CREATE TABLE personas (
    persona_id UUID PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    genero VARCHAR(40) NOT NULL,
    edad INTEGER NOT NULL CHECK (edad BETWEEN 0 AND 150),
    identificacion VARCHAR(40) NOT NULL UNIQUE,
    direccion VARCHAR(240) NOT NULL,
    telefono VARCHAR(30) NOT NULL
);

CREATE TABLE clientes (
    persona_id UUID PRIMARY KEY REFERENCES personas(persona_id) ON DELETE CASCADE,
    cliente_id VARCHAR(40) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(100) NOT NULL,
    estado BOOLEAN NOT NULL
);
