package com.autoecole.notification.listener;

import com.autoecole.notification.configuration.RabbitConfig;
import com.autoecole.notification.event.SeanceEvent;
import com.autoecole.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener RabbitMQ : écoute la file durable seance.notification.queue
 * et délègue le traitement complet (persistance BD + envoi d'email) à NotificationService.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeanceEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitConfig.SEANCE_NOTIFICATION_QUEUE)
    public void handleSeanceEvent(SeanceEvent event) {
        log.info("Événement RabbitMQ reçu : type={}, seanceId={}, candidat={}, moniteur={}",
                event.getEventType(), event.getSeanceId(), event.getCandidatEmail(), event.getMoniteurEmail());
        notificationService.processSeanceEvent(event);
    }
}
