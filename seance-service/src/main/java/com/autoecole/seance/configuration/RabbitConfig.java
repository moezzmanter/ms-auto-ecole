package com.autoecole.seance.configuration;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration RabbitMQ (côté Producteur).
 * Définit l'Exchange, les routing keys et la sérialisation JSON des événements.
 */
@Configuration
public class RabbitConfig {

    public static final String SEANCES_EXCHANGE = "seances.exchange";
    public static final String ROUTING_KEY_SEANCE_CREATED = "seance.created";
    public static final String ROUTING_KEY_SEANCE_CANCELLED = "seance.cancelled";

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter("com.autoecole.seance.event");
    }
}
