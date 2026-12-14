package com.bank.customer.api.dto;

import jakarta.validation.constraints.*;

public record ClienteRequest(
    @NotBlank @Size(max=40) String clienteId,
    @NotBlank @Size(min=4,max=100) String contrasena,
    @NotNull Boolean estado,
    @NotBlank @Size(max=120) String nombre,
    @NotBlank @Size(max=40) String genero,
    @NotNull @Min(0) @Max(150) Integer edad,
    @NotBlank @Size(max=40) String identificacion,
    @NotBlank @Size(max=240) String direccion,
    @NotBlank @Size(max=30) String telefono) { }
