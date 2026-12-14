package com.bank.account.application;

import com.bank.account.domain.*;
import com.bank.account.api.dto.CuentaRequest;
import com.bank.account.infrastructure.persistence.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import java.math.BigDecimal;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties={"spring.datasource.url=jdbc:h2:mem:account-reports;MODE=PostgreSQL;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","spring.flyway.enabled=false","spring.rabbitmq.listener.simple.auto-startup=false"})
class ReporteServiceTest {
    @Autowired ReporteService reportes;
    @Autowired ClienteProjectionRepository clientes;
    @Autowired CuentaRepository cuentas;
    @Autowired MovimientoRepository movimientos;
    @Autowired MovimientoService movimientoService;
    @Autowired CuentaService cuentaService;
    private static final String CLIENTE="CLI-REPORT";

    @BeforeEach void limpiar(){movimientos.deleteAll();cuentas.deleteAll();clientes.deleteAll();}

    @Test void reportaVariasCuentasConSaldoAlCierreYMovimientosDelRango(){
        clientes.saveAndFlush(new ClienteProjection(CLIENTE,"María Solís","ID-88",true,1,Instant.now()));
        Cuenta first=cuentas.saveAndFlush(new Cuenta("100",TipoCuenta.AHORROS,new BigDecimal("100.00"),true,CLIENTE));
        Cuenta second=cuentas.saveAndFlush(new Cuenta("200",TipoCuenta.CORRIENTE,new BigDecimal("200.00"),true,CLIENTE));
        movimientoService.crear(new com.bank.account.api.dto.MovimientoRequest(first.getCuentaId(),Instant.parse("2026-05-09T12:00:00Z"),TipoMovimiento.DEPOSITO,new BigDecimal("20.00")));
        movimientoService.crear(new com.bank.account.api.dto.MovimientoRequest(first.getCuentaId(),Instant.parse("2026-05-10T11:00:00Z"),TipoMovimiento.DEPOSITO,new BigDecimal("50.00")));
        movimientoService.crear(new com.bank.account.api.dto.MovimientoRequest(first.getCuentaId(),Instant.parse("2026-05-12T23:59:00Z"),TipoMovimiento.RETIRO,new BigDecimal("-20.00")));
        movimientoService.crear(new com.bank.account.api.dto.MovimientoRequest(second.getCuentaId(),Instant.parse("2026-05-15T12:00:00Z"),TipoMovimiento.DEPOSITO,new BigDecimal("30.00")));

        var result=reportes.estadoCuenta(CLIENTE,LocalDate.parse("2026-05-10"),LocalDate.parse("2026-05-12"));
        assertEquals("María Solís",result.nombreCliente()); assertEquals(2,result.cuentas().size());
        assertEquals(new BigDecimal("150.00"),result.cuentas().get(0).saldoAlCorte());
        assertEquals(2,result.cuentas().get(0).movimientos().size());
        assertEquals(new BigDecimal("170.00"),result.cuentas().get(0).movimientos().get(0).saldoDisponible());
        assertEquals(new BigDecimal("200.00"),result.cuentas().get(1).saldoAlCorte());
        assertTrue(result.cuentas().get(1).movimientos().isEmpty());
    }

    @Test void rechazaRangoInvertido(){
        var error=assertThrows(ValidacionException.class,()->reportes.estadoCuenta(CLIENTE,LocalDate.parse("2026-05-13"),LocalDate.parse("2026-05-12")));
        assertEquals("fechaDesde debe ser menor o igual a fechaHasta",error.getMessage());
    }

    @Test void clienteDebeExistirEnLaProyeccionLocal(){
        assertThrows(NoEncontradoException.class,()->reportes.estadoCuenta("NO-SYNC",LocalDate.parse("2026-05-01"),LocalDate.parse("2026-05-31")));
    }

    @Test void creaCuentaParaClienteProyectadoYPermiteConsultarSaldo(){
        clientes.saveAndFlush(new ClienteProjection(CLIENTE,"María Solís","ID-88",true,1,Instant.now()));
        var created=cuentaService.crear(new CuentaRequest("300",TipoCuenta.AHORROS,new BigDecimal("75.00"),true,CLIENTE));
        assertEquals(new BigDecimal("75.00"),created.saldoActual());
        assertEquals(created.cuentaId(),cuentaService.obtener(created.cuentaId()).cuentaId());
        assertEquals(1,cuentaService.listar().size());
    }
}
