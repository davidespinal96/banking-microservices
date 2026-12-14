package com.bank.account.api.dto;

import java.time.LocalDate;
import java.util.List;

public record EstadoCuentaResponse(String clienteId,String nombreCliente,String identificacionCliente,boolean clienteActivo,
                                   LocalDate fechaDesde,LocalDate fechaHasta,List<CuentaEstadoResponse> cuentas) { }
