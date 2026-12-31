package com.autoecole.notification.controller;

import com.autoecole.notification.entity.Notification;
import com.autoecole.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationRestController {

    private final NotificationService notificationService;

    @Operation(summary = "Lister toutes les notifications enregistrées")
    @GetMapping
    public ResponseEntity<List<Notification>> getAll() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }

    @Operation(summary = "Lister uniquement les notifications non lues")
    @GetMapping("/unread")
    public ResponseEntity<List<Notification>> getUnread() {
        return ResponseEntity.ok(notificationService.getUnreadNotifications());
    }

    @Operation(summary = "Lister les notifications associées à une séance")
    @GetMapping("/seance/{seanceId}")
    public ResponseEntity<List<Notification>> getBySeance(@PathVariable Integer seanceId) {
        return ResponseEntity.ok(notificationService.getBySeanceId(seanceId));
    }

    @Operation(summary = "Marquer une notification comme lue")
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Integer id) {
        Notification updated = notificationService.markAsRead(id);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Notification introuvable avec l'id " + id));
        }
        return ResponseEntity.ok(updated);
    }
}
