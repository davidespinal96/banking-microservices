package com.bank.account.infrastructure.messaging;

import com.bank.account.application.ClienteProjectionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class ClienteEventConsumerTest {
    @Test void consumeEventoJsonYLoEntregaAlServicioDeProyeccion() throws Exception {
        var projection=mock(ClienteProjectionService.class);
        var consumer=new ClienteEventConsumer(new ObjectMapper().findAndRegisterModules(),projection);
        UUID eventId=UUID.randomUUID();
        String json="""
                {"eventId":"%s","eventType":"CLIENTE_CREADO","version":1,"occurredAt":"%s","clienteId":"CLI-5","nombre":"Sara","identificacion":"ID-5","estado":true}
                """.formatted(eventId,Instant.parse("2026-12-12T12:00:00Z"));
        consumer.consumir(new Message(json.getBytes(StandardCharsets.UTF_8),new MessageProperties()));
        verify(projection).aplicar(argThat(event->event.eventId().equals(eventId) && event.clienteId().equals("CLI-5") && event.estado()));
    }
    @Test void rechazaTipoEventoNoSoportado(){
        var consumer=new ClienteEventConsumer(new ObjectMapper().findAndRegisterModules(),mock(ClienteProjectionService.class));
        String json=("{\"eventId\":\"%s\",\"eventType\":\"OTRO\",\"version\":1,\"occurredAt\":\"2026-12-12T12:00:00Z\",\"clienteId\":\"CLI-5\",\"nombre\":\"Sara\",\"identificacion\":\"ID-5\",\"estado\":true}").formatted(UUID.randomUUID());
        assertThrows(IllegalArgumentException.class,()->consumer.consumir(new Message(json.getBytes(StandardCharsets.UTF_8),new MessageProperties())));
    }
}
