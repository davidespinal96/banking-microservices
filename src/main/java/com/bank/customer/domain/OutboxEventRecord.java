package com.bank.customer.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="outbox_events")
public class OutboxEventRecord {
    @Id @Column(name="event_id",nullable=false,updatable=false) private UUID eventId;
    @Column(name="routing_key",nullable=false,length=80) private String routingKey;
    @Column(nullable=false,columnDefinition="text") private String payload;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="published_at") private Instant publishedAt;
    @Column(nullable=false) private int attempts;
    @Column(name="last_error",length=1000) private String lastError;
    protected OutboxEventRecord() { }
    public OutboxEventRecord(UUID eventId,String routingKey,String payload,Instant createdAt){this.eventId=eventId;this.routingKey=routingKey;this.payload=payload;this.createdAt=createdAt;}
    public UUID getEventId(){return eventId;} public String getRoutingKey(){return routingKey;} public String getPayload(){return payload;} public Instant getCreatedAt(){return createdAt;}
    public void markPublished(Instant at){publishedAt=at;lastError=null;}
    public void markFailed(String error){attempts++;lastError=error==null?"Fallo de publicación":error.substring(0,Math.min(error.length(),1000));}
}
