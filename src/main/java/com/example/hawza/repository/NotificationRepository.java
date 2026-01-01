package com.example.hawza.repository;

import com.example.hawza.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByStudentIdAndReadFalseOrderByCreatedAtDesc(Long studentId);

    // Add this method to find unread notifications by student ID
    List<Notification> findByStudentIdAndReadFalse(Long studentId);
    List<Notification> findByTypeAndReadFalseOrderByCreatedAtDesc(String type);
    List<Notification> findByTypeAndReadFalse(String type);
    boolean existsByStudentId(Long studentId);

}