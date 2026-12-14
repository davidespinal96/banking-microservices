package com.bank.account.infrastructure.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="eventos_cliente_procesados")
public class EventoClienteProcesado {
    @Id @Column(name="event_id",nullable=false,updatable=false) private UUID eventId;
    @Column(name="procesado_en",nullable=false) private Instant procesadoEn;
    protected EventoClienteProcesado() { }
    public EventoClienteProcesado(UUID eventId,Instant procesadoEn){this.eventId=eventId;this.procesadoEn=procesadoEn;}
}
