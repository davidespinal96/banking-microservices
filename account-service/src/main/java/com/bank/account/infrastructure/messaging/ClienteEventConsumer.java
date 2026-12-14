package com.bank.account.infrastructure.messaging;

import com.bank.account.application.ClienteProjectionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ClienteEventConsumer {
    private final ObjectMapper objectMapper; private final ClienteProjectionService projection;
    public ClienteEventConsumer(ObjectMapper objectMapper,ClienteProjectionService projection){this.objectMapper=objectMapper;this.projection=projection;}
    @RabbitListener(queues=RabbitTopology.QUEUE)
    public void consumir(Message message) throws Exception {
        ClienteEventMessage event=objectMapper.readValue(message.getBody(),ClienteEventMessage.class);
        if(!event.eventType().equals("CLIENTE_CREADO") && !event.eventType().equals("CLIENTE_ACTUALIZADO") && !event.eventType().equals("CLIENTE_DESACTIVADO"))
            throw new IllegalArgumentException("Tipo de evento de cliente no soportado");
        projection.aplicar(event);
    }
}
