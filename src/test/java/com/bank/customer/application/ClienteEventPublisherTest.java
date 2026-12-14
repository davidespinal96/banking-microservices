package com.bank.customer.application;

import com.bank.customer.domain.OutboxEventRecord;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ClienteEventPublisherTest {
    @Test void publicaJsonPersistenteYEsperaConfirmacionDelBroker() throws Exception {
        RabbitTemplate rabbit=mock(RabbitTemplate.class);
        doAnswer(invocation->{
            CorrelationData correlation=invocation.getArgument(3);
            correlation.getFuture().complete(new CorrelationData.Confirm(true,null));
            return null;
        }).when(rabbit).send(anyString(),anyString(),any(Message.class),any(CorrelationData.class));
        var publisher=new ClienteEventPublisher(rabbit);
        UUID id=UUID.randomUUID(); String body="{\"eventId\":\""+id+"\",\"eventType\":\"CLIENTE_CREADO\"}";
        publisher.publish(new OutboxEventRecord(id,"cliente.creado",body,Instant.now()));
        var messageCaptor=org.mockito.ArgumentCaptor.forClass(Message.class);
        verify(rabbit).send(eq("customer.events"),eq("cliente.creado"),messageCaptor.capture(),any(CorrelationData.class));
        assertEquals(body,new String(messageCaptor.getValue().getBody(),java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(MessageDeliveryMode.PERSISTENT,messageCaptor.getValue().getMessageProperties().getDeliveryMode());
    }

    @Test void fallaSiElBrokerNackeaElEvento() {
        RabbitTemplate rabbit=mock(RabbitTemplate.class);
        doAnswer(invocation->{
            CorrelationData correlation=invocation.getArgument(3);
            correlation.getFuture().complete(new CorrelationData.Confirm(false,"broker nack"));
            return null;
        }).when(rabbit).send(anyString(),anyString(),any(Message.class),any(CorrelationData.class));
        var publisher=new ClienteEventPublisher(rabbit);
        var event=new OutboxEventRecord(UUID.randomUUID(),"cliente.actualizado","{}",Instant.now());
        assertThrows(IllegalStateException.class,()->publisher.publish(event));
    }
}
