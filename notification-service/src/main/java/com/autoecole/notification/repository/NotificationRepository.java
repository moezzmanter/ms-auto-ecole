package com.autoecole.notification.repository;

import com.autoecole.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByLuFalseOrderByDateCreationDesc();
    List<Notification> findAllByOrderByDateCreationDesc();
    List<Notification> findBySeanceId(Integer seanceId);
}
