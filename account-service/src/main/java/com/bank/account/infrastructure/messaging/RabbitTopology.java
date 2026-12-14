package com.bank.account.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.Map;

@Configuration
public class RabbitTopology {
    public static final String EXCHANGE="customer.events";
    public static final String QUEUE="account.customer.events";
    public static final String DEAD_EXCHANGE="customer.events.dlx";
    public static final String DEAD_QUEUE="account.customer.events.dlq";
    public static final String DEAD_KEY="account.customer.events.dead";
    @Bean TopicExchange customerEventsExchange(){return new TopicExchange(EXCHANGE,true,false);}
    @Bean DirectExchange customerEventsDeadLetterExchange(){return new DirectExchange(DEAD_EXCHANGE,true,false);}
    @Bean Queue accountCustomerEventsQueue(){return new Queue(QUEUE,true,false,false,Map.of("x-dead-letter-exchange",DEAD_EXCHANGE,"x-dead-letter-routing-key",DEAD_KEY));}
    @Bean Queue accountCustomerEventsDeadLetterQueue(){return new Queue(DEAD_QUEUE,true);}
    @Bean Binding customerCreatedBinding(@Qualifier("accountCustomerEventsQueue") Queue queue,TopicExchange customerEventsExchange){return BindingBuilder.bind(queue).to(customerEventsExchange).with("cliente.creado");}
    @Bean Binding customerUpdatedBinding(@Qualifier("accountCustomerEventsQueue") Queue queue,TopicExchange customerEventsExchange){return BindingBuilder.bind(queue).to(customerEventsExchange).with("cliente.actualizado");}
    @Bean Binding customerDeactivatedBinding(@Qualifier("accountCustomerEventsQueue") Queue queue,TopicExchange customerEventsExchange){return BindingBuilder.bind(queue).to(customerEventsExchange).with("cliente.desactivado");}
    @Bean Binding deadLetterBinding(@Qualifier("accountCustomerEventsDeadLetterQueue") Queue queue,DirectExchange customerEventsDeadLetterExchange){return BindingBuilder.bind(queue).to(customerEventsDeadLetterExchange).with(DEAD_KEY);}
}
