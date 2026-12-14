package com.bank.customer.api.dto;

import java.util.UUID;

public record ClienteResponse(UUID personaId, String clienteId, String nombre, String genero, Integer edad,
                              String identificacion, String direccion, String telefono, boolean estado) { }
