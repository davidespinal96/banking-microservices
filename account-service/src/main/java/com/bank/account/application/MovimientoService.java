package com.bank.account.application;

import com.bank.account.api.AccountMapper;
import com.bank.account.api.dto.*;
import com.bank.account.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;

@Service
public class MovimientoService {
    private final MovimientoRepository movimientos; private final CuentaRepository cuentas; private final AccountMapper mapper;
    @PersistenceContext private EntityManager entityManager;
    public MovimientoService(MovimientoRepository movimientos,CuentaRepository cuentas,AccountMapper mapper){this.movimientos=movimientos;this.cuentas=cuentas;this.mapper=mapper;}
    @Transactional public MovimientoResponse crear(MovimientoRequest r){
        Cuenta cuenta=cuentas.buscarParaActualizar(r.cuentaId()).orElseThrow(()->new NoEncontradoException("Cuenta no encontrada"));
        validarCuenta(cuenta); validarValor(r.tipoMovimiento(),r.valor());
        BigDecimal saldoProvisional=cuenta.getSaldoActual().add(r.valor());
        CuentaService.asegurarSaldo(saldoProvisional);
        Movimiento nuevo=new Movimiento(r.fecha(),r.tipoMovimiento(),r.valor(),cuenta);
        nuevo.actualizarSaldo(saldoProvisional);
        Movimiento m=movimientos.save(nuevo);
        recalcular(cuenta); return mapper.toResponse(m);
    }
    @Transactional(readOnly=true) public List<MovimientoResponse> listar(){return movimientos.findAll().stream().map(mapper::toResponse).toList();}
    @Transactional(readOnly=true) public MovimientoResponse obtener(UUID id){return mapper.toResponse(buscar(id));}
    @Transactional public MovimientoResponse actualizar(UUID id,MovimientoUpdateRequest r){
        Movimiento m=movimientos.findById(id).orElseThrow(()->new NoEncontradoException("Movimiento no encontrado"));
        Cuenta cuenta=cuentas.buscarParaActualizar(m.getCuenta().getCuentaId()).orElseThrow(()->new NoEncontradoException("Cuenta no encontrada"));
        // The transaction may have waited for another update to the same account; reload the ledger row after its lock.
        entityManager.refresh(m);
        validarCuenta(cuenta); validarValor(r.tipoMovimiento(),r.valor());
        m.actualizar(r.fecha(),r.tipoMovimiento(),r.valor()); recalcular(cuenta); return mapper.toResponse(m);
    }
    @Transactional public MovimientoResponse actualizarParcial(UUID id,MovimientoPatchRequest r){
        Movimiento m=movimientos.findById(id).orElseThrow(()->new NoEncontradoException("Movimiento no encontrado"));
        Cuenta cuenta=cuentas.buscarParaActualizar(m.getCuenta().getCuentaId()).orElseThrow(()->new NoEncontradoException("Cuenta no encontrada"));
        entityManager.refresh(m);
        validarCuenta(cuenta);
        var fecha=r.fecha()!=null?r.fecha():m.getFecha();
        var tipo=r.tipoMovimiento()!=null?r.tipoMovimiento():m.getTipoMovimiento();
        var valor=r.valor()!=null?r.valor():m.getValor();
        validarValor(tipo,valor); m.actualizar(fecha,tipo,valor); recalcular(cuenta); return mapper.toResponse(m);
    }
    private void validarCuenta(Cuenta c){if(!c.isEstado())throw new ConflictoException("La cuenta está inactiva");}
    private void validarValor(TipoMovimiento tipo,BigDecimal valor){
        if(valor.signum()==0) throw new ValidacionException("El valor del movimiento no puede ser cero");
        if(tipo==TipoMovimiento.DEPOSITO && valor.signum()<0 || tipo==TipoMovimiento.RETIRO && valor.signum()>0)
            throw new ValidacionException("El signo del valor no corresponde al tipo de movimiento");
    }
    private Movimiento buscar(UUID id){return movimientos.findById(id).orElseThrow(()->new NoEncontradoException("Movimiento no encontrado"));}
    private void recalcular(Cuenta c){
        BigDecimal saldo=c.getSaldoInicial();
        for(Movimiento m:movimientos.findByCuentaCuentaIdOrderByFechaAscMovimientoIdAsc(c.getCuentaId())){
            saldo=saldo.add(m.getValor()); CuentaService.asegurarSaldo(saldo); m.actualizarSaldo(saldo);
        }
        c.actualizarSaldoActual(saldo);
    }
}
