package com.bank.account.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name="cuentas", uniqueConstraints=@UniqueConstraint(name="uk_cuentas_numero", columnNames="numero_cuenta"))
public class Cuenta {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    @Column(name="cuenta_id", nullable=false, updatable=false)
    private UUID cuentaId;
    @Column(name="numero_cuenta", nullable=false, length=30) private String numeroCuenta;
    @Enumerated(EnumType.STRING) @Column(name="tipo_cuenta", nullable=false, length=20) private TipoCuenta tipoCuenta;
    @Column(name="saldo_inicial", nullable=false, precision=19, scale=2) private BigDecimal saldoInicial;
    @Column(name="saldo_actual", nullable=false, precision=19, scale=2) private BigDecimal saldoActual;
    @Column(nullable=false) private boolean estado;
    @Column(name="cliente_id", nullable=false, length=40) private String clienteId;
    @OneToMany(mappedBy="cuenta", fetch=FetchType.LAZY)
    private List<Movimiento> movimientos = new ArrayList<>();

    protected Cuenta() { }
    public Cuenta(String numeroCuenta, TipoCuenta tipoCuenta, BigDecimal saldoInicial, boolean estado, String clienteId) {
        this.numeroCuenta=numeroCuenta; this.tipoCuenta=tipoCuenta; this.saldoInicial=saldoInicial;
        this.saldoActual=saldoInicial; this.estado=estado; this.clienteId=clienteId;
    }
    public UUID getCuentaId(){return cuentaId;} public String getNumeroCuenta(){return numeroCuenta;}
    public TipoCuenta getTipoCuenta(){return tipoCuenta;} public BigDecimal getSaldoInicial(){return saldoInicial;}
    public BigDecimal getSaldoActual(){return saldoActual;} public boolean isEstado(){return estado;}
    public String getClienteId(){return clienteId;}
    public void actualizar(String numeroCuenta, TipoCuenta tipoCuenta, BigDecimal saldoInicial, boolean estado, String clienteId) {
        this.numeroCuenta=numeroCuenta; this.tipoCuenta=tipoCuenta; this.saldoInicial=saldoInicial; this.estado=estado; this.clienteId=clienteId;
    }
    public void actualizarSaldoActual(BigDecimal saldo){ this.saldoActual=saldo; }
}
