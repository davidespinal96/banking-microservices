package com.bank.customer.application;

import java.time.Instant;
import java.util.UUID;

public record ClienteEvent(UUID eventId, String eventType, long version, Instant occurredAt, String clienteId,
                           String nombre, String identificacion, boolean estado) { }
