package com.autoecole.notification.configuration;

import com.autoecole.notification.event.SeanceEvent;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Configuration RabbitMQ (côté Consommateur - conforme au TP7).
 * Déclare le TopicExchange, la Queue durable, le Binding ("seance.*")
 * et le convertisseur JSON avec mapping de classe inter-microservices.
 */
@Configuration
public class RabbitConfig {

    public static final String SEANCES_EXCHANGE = "seances.exchange";
    public static final String SEANCE_NOTIFICATION_QUEUE = "seance.notification.queue";
    public static final String ROUTING_KEY_PATTERN = "seance.*";

    @Bean
    public TopicExchange seancesExchange() {
        return new TopicExchange(SEANCES_EXCHANGE);
    }

    @Bean
    public Queue seanceNotificationQueue() {
        return QueueBuilder.durable(SEANCE_NOTIFICATION_QUEUE).build();
    }

    @Bean
    public Binding seanceNotificationBinding(Queue seanceNotificationQueue, TopicExchange seancesExchange) {
        return BindingBuilder.bind(seanceNotificationQueue)
                .to(seancesExchange)
                .with(ROUTING_KEY_PATTERN);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        DefaultClassMapper classMapper = new DefaultClassMapper();
        classMapper.setTrustedPackages("com.autoecole.seance.event", "com.autoecole.notification.event");
        classMapper.setIdClassMapping(Map.of(
                "com.autoecole.seance.event.SeanceEvent", SeanceEvent.class
        ));
        converter.setClassMapper(classMapper);
        return converter;
    }
}
