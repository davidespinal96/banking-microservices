package com.bank.customer.application;

import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;

@Component
public class ClienteEventHandler {
    private final OutboxService outbox;
    public ClienteEventHandler(OutboxService outbox) { this.outbox = outbox; }
    @EventListener
    public void enqueue(ClienteEvent event) { outbox.enqueue(event); }
}
