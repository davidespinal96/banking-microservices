package com.bank.customer.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "clientes", uniqueConstraints = @UniqueConstraint(name = "uk_clientes_cliente_id", columnNames = "cliente_id"))
@PrimaryKeyJoinColumn(name = "persona_id")
public class Cliente extends Persona {
    @Column(name = "cliente_id", nullable = false, updatable = false, length = 40)
    private String clienteId;
    @Column(name = "contrasena_hash", nullable = false, length = 100)
    private String contrasenaHash;
    @Column(nullable = false)
    private boolean estado;

    protected Cliente() { }
    public Cliente(String clienteId, String contrasenaHash, boolean estado, String nombre, String genero, Integer edad,
                   String identificacion, String direccion, String telefono) {
        super(nombre, genero, edad, identificacion, direccion, telefono);
        this.clienteId=clienteId; this.contrasenaHash=contrasenaHash; this.estado=estado;
    }
    public String getClienteId() { return clienteId; }
    public boolean isEstado() { return estado; }
    public void actualizarEstado(boolean estado) { this.estado=estado; }
    public void actualizarHashContrasena(String hash) { this.contrasenaHash=hash; }
}
