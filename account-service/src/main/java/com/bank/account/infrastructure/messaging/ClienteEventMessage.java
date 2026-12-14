package com.bank.account.infrastructure.messaging;

import java.time.Instant;
import java.util.UUID;

public record ClienteEventMessage(UUID eventId,String eventType,long version,Instant occurredAt,String clienteId,
                                  String nombre,String identificacion,boolean estado) { }
