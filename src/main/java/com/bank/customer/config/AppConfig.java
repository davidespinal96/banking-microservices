package com.bank.customer.config;

import com.bank.customer.application.ClienteEventPublisher;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean TopicExchange customerEventsExchange() { return new TopicExchange(ClienteEventPublisher.EXCHANGE, true, false); }
}
