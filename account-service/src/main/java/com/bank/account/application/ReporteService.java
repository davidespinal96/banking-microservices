package com.bank.account.application;

import com.bank.account.api.dto.*;
import com.bank.account.domain.*;
import com.bank.account.infrastructure.persistence.ClienteProjectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
public class ReporteService {
    private final ClienteProjectionRepository clientes; private final CuentaRepository cuentas; private final MovimientoRepository movimientos;
    public ReporteService(ClienteProjectionRepository clientes,CuentaRepository cuentas,MovimientoRepository movimientos){this.clientes=clientes;this.cuentas=cuentas;this.movimientos=movimientos;}

    @Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public EstadoCuentaResponse estadoCuenta(String clienteId,LocalDate fechaDesde,LocalDate fechaHasta){
        if(clienteId==null || clienteId.isBlank()) throw new ValidacionException("clienteId es obligatorio");
        if(fechaDesde==null || fechaHasta==null) throw new ValidacionException("fechaDesde y fechaHasta son obligatorias");
        if(fechaDesde.isAfter(fechaHasta)) throw new ValidacionException("fechaDesde debe ser menor o igual a fechaHasta");
        var cliente=clientes.findById(clienteId).orElseThrow(()->new NoEncontradoException("Cliente no sincronizado en account-service"));
        Instant inicio; Instant finExclusivo;
        try {
            inicio=fechaDesde.atStartOfDay(ZoneOffset.UTC).toInstant();
            finExclusivo=fechaHasta.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        } catch(DateTimeException e) { throw new ValidacionException("El rango de fechas está fuera del intervalo soportado"); }
        List<CuentaEstadoResponse> reporte=cuentas.findAllByClienteIdOrderByNumeroCuentaAsc(clienteId).stream().map(c->{
            var detalle=movimientos.findByCuentaCuentaIdAndFechaGreaterThanEqualAndFechaLessThanOrderByFechaAscMovimientoIdAsc(c.getCuentaId(),inicio,finExclusivo)
                    .stream().map(m->new MovimientoEstadoResponse(m.getMovimientoId(),m.getFecha(),m.getTipoMovimiento(),m.getValor(),m.getSaldo())).toList();
            var saldoCorte=movimientos.findFirstByCuentaCuentaIdAndFechaLessThanOrderByFechaDescMovimientoIdDesc(c.getCuentaId(),finExclusivo)
                    .map(Movimiento::getSaldo).orElse(c.getSaldoInicial());
            return new CuentaEstadoResponse(c.getNumeroCuenta(),c.getTipoCuenta(),c.isEstado(),c.getSaldoInicial(),saldoCorte,detalle);
        }).toList();
        return new EstadoCuentaResponse(cliente.getClienteId(),cliente.getNombre(),cliente.getIdentificacion(),cliente.isEstado(),fechaDesde,fechaHasta,reporte);
    }
}
