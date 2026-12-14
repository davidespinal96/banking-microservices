package com.bank.customer.application;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import com.bank.customer.domain.OutboxEventRecord;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
public class ClienteEventPublisher {
    public static final String EXCHANGE = "customer.events";
    private final RabbitTemplate rabbitTemplate;
    public ClienteEventPublisher(RabbitTemplate rabbitTemplate) { this.rabbitTemplate = rabbitTemplate; }
    public void publish(OutboxEventRecord event) throws Exception {
        MessageProperties properties=new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        properties.setMessageId(event.getEventId().toString());
        CorrelationData correlation=new CorrelationData(event.getEventId().toString());
        Message message=new Message(event.getPayload().getBytes(StandardCharsets.UTF_8),properties);
        rabbitTemplate.send(EXCHANGE,event.getRoutingKey(),message,correlation);
        var confirmation=correlation.getFuture().get(5,TimeUnit.SECONDS);
        if(!confirmation.isAck()) throw new IllegalStateException("RabbitMQ rechazó el evento: "+confirmation.getReason());
        if(correlation.getReturned()!=null) throw new IllegalStateException("No existe una cola enlazada para "+event.getRoutingKey());
    }
}
