package com.bank.account.application;

import com.bank.account.api.AccountMapper;
import com.bank.account.api.dto.*;
import com.bank.account.domain.*;
import com.bank.account.infrastructure.persistence.ClienteProjectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class CuentaService {
    private final CuentaRepository cuentas; private final MovimientoRepository movimientos; private final AccountMapper mapper; private final ClienteProjectionRepository clientes;
    public CuentaService(CuentaRepository cuentas,MovimientoRepository movimientos,AccountMapper mapper,ClienteProjectionRepository clientes){this.cuentas=cuentas;this.movimientos=movimientos;this.mapper=mapper;this.clientes=clientes;}
    @Transactional public CuentaResponse crear(CuentaRequest r){
        validarClienteActivo(r.clienteId());
        if(cuentas.existsByNumeroCuenta(r.numeroCuenta())) throw new ConflictoException("El número de cuenta ya está registrado");
        return mapper.toResponse(cuentas.save(new Cuenta(r.numeroCuenta(),r.tipoCuenta(),r.saldoInicial(),r.estado(),r.clienteId())));
    }
    @Transactional(readOnly=true) public List<CuentaResponse> listar(){return cuentas.findAll().stream().map(mapper::toResponse).toList();}
    @Transactional(readOnly=true) public CuentaResponse obtener(UUID id){return mapper.toResponse(buscar(id));}
    @Transactional public CuentaResponse actualizar(UUID id,CuentaRequest r){
        Cuenta c=buscarBloqueada(id); validarNumero(r.numeroCuenta(),id);
        if(!c.getClienteId().equals(r.clienteId())) validarClienteActivo(r.clienteId());
        c.actualizar(r.numeroCuenta(),r.tipoCuenta(),r.saldoInicial(),r.estado(),r.clienteId());
        recalcular(c); return mapper.toResponse(c);
    }
    private void validarNumero(String numero,UUID id){if(cuentas.existsByNumeroCuentaAndCuentaIdNot(numero,id))throw new ConflictoException("El número de cuenta ya está registrado");}
    private void validarClienteActivo(String clienteId){
        var cliente=clientes.findById(clienteId).orElseThrow(()->new ConflictoException("Cliente aún no sincronizado en account-service"));
        if(!cliente.isEstado())throw new ConflictoException("El cliente está inactivo");
    }
    private Cuenta buscar(UUID id){return cuentas.findById(id).orElseThrow(()->new NoEncontradoException("Cuenta no encontrada"));}
    private Cuenta buscarBloqueada(UUID id){return cuentas.buscarParaActualizar(id).orElseThrow(()->new NoEncontradoException("Cuenta no encontrada"));}
    private void recalcular(Cuenta c){
        BigDecimal saldo=c.getSaldoInicial();
        for(Movimiento m:movimientos.findByCuentaCuentaIdOrderByFechaAscMovimientoIdAsc(c.getCuentaId())){
            saldo=saldo.add(m.getValor()); asegurarSaldo(saldo); m.actualizarSaldo(saldo);
        }
        c.actualizarSaldoActual(saldo);
    }
    static void asegurarSaldo(BigDecimal saldo){if(saldo.signum()<0)throw new ConflictoException("Saldo no disponible");}
}
