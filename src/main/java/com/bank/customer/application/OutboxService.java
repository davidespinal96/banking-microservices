package com.bank.customer.application;

import com.bank.customer.domain.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class OutboxService {
    private static final Logger log=LoggerFactory.getLogger(OutboxService.class);
    private final OutboxEventRepository repository; private final ObjectMapper objectMapper; private final ClienteEventPublisher publisher;
    public OutboxService(OutboxEventRepository repository,ObjectMapper objectMapper,ClienteEventPublisher publisher){this.repository=repository;this.objectMapper=objectMapper;this.publisher=publisher;}

    @Transactional(propagation=Propagation.MANDATORY)
    public void enqueue(ClienteEvent event){
        try { repository.save(new OutboxEventRecord(event.eventId(),routingKey(event.eventType()),objectMapper.writeValueAsString(event),event.occurredAt())); }
        catch(JsonProcessingException e){throw new IllegalStateException("No se pudo serializar el evento de cliente",e);}
    }

    @Scheduled(fixedDelayString="${outbox.publish-delay-ms:2000}")
    @Transactional
    public void publishPending(){
        for(OutboxEventRecord event:repository.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc()){
            try { publisher.publish(event); event.markPublished(Instant.now()); }
            catch(Exception e){event.markFailed(e.getMessage()); log.warn("No se publicó el evento {}. Se reintentará: {}",event.getEventId(),e.getMessage());}
        }
    }
    private String routingKey(String type){return switch(type){
        case "CLIENTE_CREADO" -> "cliente.creado";
        case "CLIENTE_ACTUALIZADO" -> "cliente.actualizado";
        case "CLIENTE_DESACTIVADO" -> "cliente.desactivado";
        default -> throw new IllegalArgumentException("Tipo de evento desconocido: "+type);
    };}
}
