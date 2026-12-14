package com.bank.account.application;

import com.bank.account.api.AccountMapper;
import com.bank.account.api.dto.MovimientoRequest;
import com.bank.account.domain.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MovimientoServiceTest {
    @Test void depositoPositivoIncrementaSaldoYRegistraSaldoResultante(){
        var fixture=new Fixture("100.00");
        var response=fixture.service.crear(new MovimientoRequest(fixture.id,Instant.parse("2026-12-12T12:00:00Z"),TipoMovimiento.DEPOSITO,new BigDecimal("25.00")));
        assertEquals(new BigDecimal("125.00"),fixture.cuenta.getSaldoActual());
        assertEquals(new BigDecimal("125.00"),response.saldo());
        assertEquals(new BigDecimal("25.00"),response.valor());
    }
    @Test void retiroNegativoDisminuyeSaldo(){
        var fixture=new Fixture("100.00");
        var response=fixture.service.crear(new MovimientoRequest(fixture.id,Instant.parse("2026-12-12T12:00:00Z"),TipoMovimiento.RETIRO,new BigDecimal("-40.00")));
        assertEquals(new BigDecimal("60.00"),fixture.cuenta.getSaldoActual());
        assertEquals(new BigDecimal("60.00"),response.saldo());
    }
    @Test void retiroMayorAlSaldoUsaMensajeExacto(){
        var fixture=new Fixture("100.00");
        var error=assertThrows(ConflictoException.class,()->fixture.service.crear(new MovimientoRequest(fixture.id,Instant.now(),TipoMovimiento.RETIRO,new BigDecimal("-100.01"))));
        assertEquals("Saldo no disponible",error.getMessage());
    }
    @Test void rechazaSignoInconsistenteAntesDeGuardar(){
        var fixture=new Fixture("100.00");
        assertThrows(ValidacionException.class,()->fixture.service.crear(new MovimientoRequest(fixture.id,Instant.now(),TipoMovimiento.RETIRO,new BigDecimal("10.00"))));
        verify(fixture.movimientos,never()).save(any());
    }
    private static class Fixture {
        final UUID id=UUID.randomUUID(); final Cuenta cuenta;
        final MovimientoRepository movimientos=mock(MovimientoRepository.class); final CuentaRepository cuentas=mock(CuentaRepository.class); final MovimientoService service;
        Fixture(String initial){
            cuenta=new Cuenta("0001",TipoCuenta.AHORROS,new BigDecimal(initial),true,"CLIENTE-1");
            when(cuentas.buscarParaActualizar(id)).thenReturn(Optional.of(cuenta));
            when(movimientos.save(any())).thenAnswer(invocation->{Movimiento movement=invocation.getArgument(0); captured.add(movement); return movement;});
            // The service asks for the account's generated key; the mocked account has no database-generated key.
            when(movimientos.findByCuentaCuentaIdOrderByFechaAscMovimientoIdAsc(null)).thenAnswer(invocation->captured);
            service=new MovimientoService(movimientos,cuentas,new AccountMapper());
        }
        final List<Movimiento> captured=new ArrayList<>();
    }
}
