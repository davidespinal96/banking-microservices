package com.bank.account.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="movimientos")
public class Movimiento {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    @Column(name="movimiento_id", nullable=false, updatable=false)
    private UUID movimientoId;
    @Column(nullable=false) private Instant fecha;
    @Enumerated(EnumType.STRING) @Column(name="tipo_movimiento", nullable=false, length=20) private TipoMovimiento tipoMovimiento;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal valor;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal saldo;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="cuenta_id", nullable=false, foreignKey=@ForeignKey(name="fk_movimientos_cuenta"))
    private Cuenta cuenta;

    protected Movimiento() { }
    public Movimiento(Instant fecha, TipoMovimiento tipoMovimiento, BigDecimal valor, Cuenta cuenta) {
        this.fecha=fecha; this.tipoMovimiento=tipoMovimiento; this.valor=valor; this.cuenta=cuenta;
    }
    public UUID getMovimientoId(){return movimientoId;} public Instant getFecha(){return fecha;}
    public TipoMovimiento getTipoMovimiento(){return tipoMovimiento;} public BigDecimal getValor(){return valor;}
    public BigDecimal getSaldo(){return saldo;} public Cuenta getCuenta(){return cuenta;}
    public void actualizar(Instant fecha, TipoMovimiento tipoMovimiento, BigDecimal valor) { this.fecha=fecha; this.tipoMovimiento=tipoMovimiento; this.valor=valor; }
    public void actualizarSaldo(BigDecimal saldo){this.saldo=saldo;}
}
