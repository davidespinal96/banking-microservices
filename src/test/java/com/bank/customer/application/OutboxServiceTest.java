package com.bank.customer.application;

import com.bank.customer.domain.OutboxEventRepository;
import com.bank.customer.domain.OutboxEventRecord;
import com.bank.customer.application.ClienteEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.beans.factory.annotation.Autowired;
import org.mockito.Mockito;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({OutboxService.class,OutboxServiceTest.Config.class})
class OutboxServiceTest {
    @Autowired OutboxService outbox;
    @Autowired OutboxEventRepository repository;

    @Test void guardaEventoYRoutingKeyEnLaBaseTransaccional(){
        UUID id=UUID.randomUUID();
        outbox.enqueue(new ClienteEvent(id,"CLIENTE_DESACTIVADO",3,Instant.parse("2026-12-12T12:00:00Z"),"CLI-3","Luis","ID-3",false));
        OutboxEventRecord record=repository.findById(id).orElseThrow();
        assertEquals("cliente.desactivado",record.getRoutingKey());
        assertTrue(record.getPayload().contains("\"clienteId\":\"CLI-3\""));
    }

    @TestConfiguration static class Config {
        @Bean ObjectMapper outboxObjectMapper(){return new ObjectMapper().findAndRegisterModules();}
        @Bean @Primary ClienteEventPublisher mockPublisher(){return Mockito.mock(ClienteEventPublisher.class);}
    }
}
