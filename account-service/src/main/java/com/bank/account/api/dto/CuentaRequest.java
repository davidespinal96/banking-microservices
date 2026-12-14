package com.bank.account.api.dto;

import com.bank.account.domain.TipoCuenta;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CuentaRequest(@NotBlank @Size(max=30) String numeroCuenta,
                            @NotNull TipoCuenta tipoCuenta,
                            @NotNull @DecimalMin("0.00") @Digits(integer=17,fraction=2) BigDecimal saldoInicial,
                            @NotNull Boolean estado,
                            @NotBlank @Size(max=40) String clienteId) { }
