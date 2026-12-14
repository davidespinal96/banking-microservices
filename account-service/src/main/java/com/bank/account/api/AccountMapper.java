package com.bank.account.api;

import com.bank.account.api.dto.*;
import com.bank.account.domain.*;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {
    public CuentaResponse toResponse(Cuenta c) { return new CuentaResponse(c.getCuentaId(),c.getNumeroCuenta(),c.getTipoCuenta(),c.getSaldoInicial(),c.getSaldoActual(),c.isEstado(),c.getClienteId()); }
    public MovimientoResponse toResponse(Movimiento m) { return new MovimientoResponse(m.getMovimientoId(),m.getFecha(),m.getTipoMovimiento(),m.getValor(),m.getSaldo(),m.getCuenta().getCuentaId()); }
}
