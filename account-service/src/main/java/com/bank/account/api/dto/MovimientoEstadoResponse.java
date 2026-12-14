package com.bank.account.api.dto;

import com.bank.account.domain.TipoMovimiento;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MovimientoEstadoResponse(UUID movimientoId,Instant fecha,TipoMovimiento tipoMovimiento,
                                       BigDecimal valor,BigDecimal saldoDisponible) { }
