package com.bank.customer.api.dto;

import jakarta.validation.constraints.*;

public record ClientePatchRequest(
    @Size(min=4,max=100) String contrasena,
    Boolean estado,
    @Pattern(regexp="(?s).*\\S.*") @Size(max=120) String nombre,
    @Pattern(regexp="(?s).*\\S.*") @Size(max=40) String genero,
    @Min(0) @Max(150) Integer edad,
    @Pattern(regexp="(?s).*\\S.*") @Size(max=40) String identificacion,
    @Pattern(regexp="(?s).*\\S.*") @Size(max=240) String direccion,
    @Pattern(regexp="(?s).*\\S.*") @Size(max=30) String telefono) { }
