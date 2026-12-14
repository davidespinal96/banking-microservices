package com.bank.account.api.dto;

import com.bank.account.domain.TipoMovimiento;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import java.time.Instant;

public record MovimientoPatchRequest(Instant fecha,TipoMovimiento tipoMovimiento,@Digits(integer=17,fraction=2) BigDecimal valor) { }
