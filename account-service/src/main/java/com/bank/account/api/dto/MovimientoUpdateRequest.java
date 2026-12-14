package com.bank.account.api.dto;

import com.bank.account.domain.TipoMovimiento;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public record MovimientoUpdateRequest(@NotNull Instant fecha,
                                      @NotNull TipoMovimiento tipoMovimiento,
                                      @NotNull @Digits(integer=17,fraction=2) BigDecimal valor) { }
