package com.bank.account.api.dto;

import com.bank.account.domain.TipoCuenta;
import java.math.BigDecimal;
import java.util.List;

public record CuentaEstadoResponse(String numeroCuenta,TipoCuenta tipoCuenta,boolean estado,BigDecimal saldoInicial,
                                   BigDecimal saldoAlCorte,List<MovimientoEstadoResponse> movimientos) { }
