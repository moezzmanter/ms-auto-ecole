package com.autoecole.notification.service;

import com.autoecole.notification.entity.Notification;
import com.autoecole.notification.event.SeanceEvent;
import com.autoecole.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    @Value("${autoecole.mail.from:noreply@autoecole.tn}")
    private String mailFrom;

    public void processSeanceEvent(SeanceEvent event) {
        boolean isCancelled = "CANCELLED".equalsIgnoreCase(event.getEventType());
        String dateText = event.getDateSeance() != null ? event.getDateSeance().format(FORMATTER) : "non précisée";

        String sujet = isCancelled
                ? "Auto-École : Séance #" + event.getSeanceId() + " annulée"
                : "Auto-École : Nouvelle séance #" + event.getSeanceId() + " planifiée";

        String messageCandidat = String.format(
                "Bonjour %s,%n%nVotre séance de %s prévue le %s avec le moniteur %s a été %s.%n%nCordialement,%nL'équipe Auto-École.",
                event.getCandidatNom(),
                event.getTypeSeance(),
                dateText,
                event.getMoniteurNom(),
                isCancelled ? "ANNULÉE" : "PLANIFIÉE"
        );

        String messageMoniteur = String.format(
                "Bonjour %s,%n%nLa séance de %s prévue le %s avec le candidat %s a été %s.%n%nCordialement,%nL'équipe Auto-École.",
                event.getMoniteurNom(),
                event.getTypeSeance(),
                dateText,
                event.getCandidatNom(),
                isCancelled ? "ANNULÉE" : "PLANIFIÉE"
        );

        if (event.getCandidatEmail() != null && !event.getCandidatEmail().isBlank()) {
            saveAndSend(event, event.getCandidatEmail(), sujet, messageCandidat);
        }
        if (event.getMoniteurEmail() != null && !event.getMoniteurEmail().isBlank()) {
            saveAndSend(event, event.getMoniteurEmail(), sujet, messageMoniteur);
        }
    }

    private void saveAndSend(SeanceEvent event, String toEmail, String sujet, String body) {
        boolean sent = false;
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(mailFrom);
            mail.setTo(toEmail);
            mail.setSubject(sujet);
            mail.setText(body);
            mailSender.send(mail);
            sent = true;
            log.info("Email envoyé à {} pour séance #{}", toEmail, event.getSeanceId());
        } catch (Exception ex) {
            log.warn("Échec envoi email à {} (la notification est quand même sauvegardée en BD) : {}",
                    toEmail, ex.getMessage());
        }

        Notification notification = new Notification();
        notification.setSeanceId(event.getSeanceId());
        notification.setEventType(event.getEventType());
        notification.setDestinataireEmail(toEmail);
        notification.setSujet(sujet);
        notification.setMessage(body);
        notification.setEmailEnvoye(sent);
        notification.setLu(false);
        notification.setDateCreation(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAllByOrderByDateCreationDesc();
    }

    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications() {
        return notificationRepository.findByLuFalseOrderByDateCreationDesc();
    }

    @Transactional(readOnly = true)
    public List<Notification> getBySeanceId(Integer seanceId) {
        return notificationRepository.findBySeanceId(seanceId);
    }

    public Notification markAsRead(Integer id) {
        Notification notification = notificationRepository.findById(id).orElse(null);
        if (notification == null) return null;
        notification.setLu(true);
        return notificationRepository.save(notification);
    }
}
