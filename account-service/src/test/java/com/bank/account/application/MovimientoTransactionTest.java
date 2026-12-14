package com.bank.account.application;

import com.bank.account.api.dto.MovimientoRequest;
import com.bank.account.domain.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties={"spring.datasource.url=jdbc:h2:mem:account-transactions;MODE=PostgreSQL;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","spring.flyway.enabled=false","spring.rabbitmq.listener.simple.auto-startup=false"})
class MovimientoTransactionTest {
    @Autowired private MovimientoService service;
    @Autowired private CuentaRepository cuentas;
    @Autowired private MovimientoRepository movimientos;
    @Autowired private CuentaService cuentaService;

    @BeforeEach void limpiar(){movimientos.deleteAll();cuentas.deleteAll();}

    @Test void saldoInsuficienteEnRecalculoHistoricoHaceRollbackDelMovimientoYDelSaldo(){
        Cuenta cuenta=cuentas.saveAndFlush(new Cuenta("ACC-ROLLBACK",TipoCuenta.AHORROS,new BigDecimal("0.00"),true,"CLI-1"));
        UUID accountId=cuenta.getCuentaId();
        service.crear(new MovimientoRequest(accountId,Instant.parse("2026-12-12T10:00:00Z"),TipoMovimiento.DEPOSITO,new BigDecimal("100.00")));
        service.crear(new MovimientoRequest(accountId,Instant.parse("2026-12-12T11:00:00Z"),TipoMovimiento.RETIRO,new BigDecimal("-50.00")));
        var error=assertThrows(ConflictoException.class,()->service.crear(new MovimientoRequest(accountId,Instant.parse("2026-12-12T09:00:00Z"),TipoMovimiento.RETIRO,new BigDecimal("-10.00"))));
        assertEquals("Saldo no disponible",error.getMessage());
        assertEquals(2,movimientos.count());
        assertEquals(new BigDecimal("50.00"),cuentas.findById(accountId).orElseThrow().getSaldoActual());
    }

    @Test void depositoYRetiroPersistenMovimientosYActualizanSaldoDisponible(){
        Cuenta cuenta=cuentas.saveAndFlush(new Cuenta("ACC-FLOW",TipoCuenta.AHORROS,new BigDecimal("100.00"),true,"CLI-FLOW"));
        UUID accountId=cuenta.getCuentaId();
        var deposit=service.crear(new MovimientoRequest(accountId,Instant.parse("2026-12-12T10:00:00Z"),TipoMovimiento.DEPOSITO,new BigDecimal("50.00")));
        var withdrawal=service.crear(new MovimientoRequest(accountId,Instant.parse("2026-12-12T11:00:00Z"),TipoMovimiento.RETIRO,new BigDecimal("-30.00")));
        assertEquals(new BigDecimal("150.00"),deposit.saldo());
        assertEquals(new BigDecimal("120.00"),withdrawal.saldo());
        assertEquals(2,movimientos.count());
        assertEquals(new BigDecimal("120.00"),cuentas.findById(accountId).orElseThrow().getSaldoActual());
    }

    @Test void retiroSuperiorAlSaldoNoRegistraMovimiento(){
        Cuenta cuenta=cuentas.saveAndFlush(new Cuenta("ACC-NO-FUNDS",TipoCuenta.AHORROS,new BigDecimal("10.00"),true,"CLI-NF"));
        var error=assertThrows(ConflictoException.class,()->service.crear(new MovimientoRequest(cuenta.getCuentaId(),Instant.now(),TipoMovimiento.RETIRO,new BigDecimal("-10.01"))));
        assertEquals("Saldo no disponible",error.getMessage());
        assertEquals(0,movimientos.count());
        assertEquals(new BigDecimal("10.00"),cuentas.findById(cuenta.getCuentaId()).orElseThrow().getSaldoActual());
    }

    @Test void dosRetirosConcurrentesNoPuedenSobregirarLaCuenta() throws Exception {
        Cuenta cuenta=cuentas.saveAndFlush(new Cuenta("ACC-CONCURRENT",TipoCuenta.AHORROS,new BigDecimal("100.00"),true,"CLI-2"));
        UUID accountId=cuenta.getCuentaId(); Instant fecha=Instant.now();
        CountDownLatch start=new CountDownLatch(1);
        try(ExecutorService pool=Executors.newFixedThreadPool(2)){
            Future<Boolean> first=pool.submit(()->retirarCuandoInicie(start,accountId,fecha));
            Future<Boolean> second=pool.submit(()->retirarCuandoInicie(start,accountId,fecha));
            start.countDown();
            assertNotEquals(first.get(10,TimeUnit.SECONDS),second.get(10,TimeUnit.SECONDS));
        }
        assertEquals(1,movimientos.count());
        assertEquals(new BigDecimal("20.00"),cuentas.findById(accountId).orElseThrow().getSaldoActual());
    }

    private boolean retirarCuandoInicie(CountDownLatch start,UUID cuentaId,Instant fecha) throws InterruptedException {
        start.await();
        try { service.crear(new MovimientoRequest(cuentaId,fecha,TipoMovimiento.RETIRO,new BigDecimal("-80.00"))); return true; }
        catch(ConflictoException e){assertEquals("Saldo no disponible",e.getMessage());return false;}
    }
}
