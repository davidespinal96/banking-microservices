package com.bank.account.infrastructure.persistence;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="cliente_proyecciones")
public class ClienteProjection {
    @Id @Column(name="cliente_id",nullable=false,length=40) private String clienteId;
    @Column(nullable=false,length=120) private String nombre;
    @Column(nullable=false,length=40) private String identificacion;
    @Column(nullable=false) private boolean estado;
    @Column(nullable=false) private long version;
    @Column(name="actualizado_en",nullable=false) private Instant actualizadoEn;
    protected ClienteProjection() { }
    public ClienteProjection(String clienteId,String nombre,String identificacion,boolean estado,long version,Instant actualizadoEn){this.clienteId=clienteId;this.nombre=nombre;this.identificacion=identificacion;this.estado=estado;this.version=version;this.actualizadoEn=actualizadoEn;}
    public String getClienteId(){return clienteId;} public String getNombre(){return nombre;} public String getIdentificacion(){return identificacion;}
    public boolean isEstado(){return estado;} public long getVersion(){return version;}
    public void aplicar(String nombre,String identificacion,boolean estado,long version,Instant actualizadoEn){this.nombre=nombre;this.identificacion=identificacion;this.estado=estado;this.version=version;this.actualizadoEn=actualizadoEn;}
}
