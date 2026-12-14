package com.bank.customer.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "personas")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "persona_id", nullable = false, updatable = false)
    private UUID personaId;

    @Column(nullable = false, length = 120) private String nombre;
    @Column(nullable = false, length = 40) private String genero;
    @Column(nullable = false) private Integer edad;
    @Column(nullable = false, unique = true, length = 40) private String identificacion;
    @Column(nullable = false, length = 240) private String direccion;
    @Column(nullable = false, length = 30) private String telefono;
    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected Persona() { }
    protected Persona(String nombre, String genero, Integer edad, String identificacion, String direccion, String telefono) {
        this.nombre = nombre; this.genero = genero; this.edad = edad; this.identificacion = identificacion;
        this.direccion = direccion; this.telefono = telefono;
    }
    public UUID getPersonaId() { return personaId; }
    public String getNombre() { return nombre; }
    public String getGenero() { return genero; }
    public Integer getEdad() { return edad; }
    public String getIdentificacion() { return identificacion; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public long getVersion() { return version; }
    public void actualizarDatos(String nombre, String genero, Integer edad, String identificacion, String direccion, String telefono) {
        this.nombre=nombre; this.genero=genero; this.edad=edad; this.identificacion=identificacion; this.direccion=direccion; this.telefono=telefono;
    }
}
