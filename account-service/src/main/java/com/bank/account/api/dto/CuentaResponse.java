package com.bank.account.api.dto;

import com.bank.account.domain.TipoCuenta;
import java.math.BigDecimal;
import java.util.UUID;

public record CuentaResponse(UUID cuentaId,String numeroCuenta,TipoCuenta tipoCuenta,BigDecimal saldoInicial,
                             BigDecimal saldoActual,boolean estado,String clienteId) { }
