// src/main/java/com/example/hawza/service/ContactService.java
package com.example.hawza.service;

import com.example.hawza.model.ContactMessage;
import com.example.hawza.model.Notification;
import com.example.hawza.repository.ContactMessageRepository;
import com.example.hawza.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.time.LocalDateTime;

@Service
public class ContactService {

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    public void saveContactMessage(ContactMessage contactMessage) {
        // Save contact message
        contactMessageRepository.save(contactMessage);

        // Create admin notification
        Notification notification = new Notification();
        String safeMessage = HtmlUtils.htmlEscape(contactMessage.getMessage());

        notification.setMessage("رسالة تواصل جديدة من: " +
                contactMessage.getEmail() +"<br>"+
                "محتوى الرسالة:<br>" +
                safeMessage+"<br>"+contactMessage.getFirstName()+" "+contactMessage.getLastName());  // Use sanitized version

        // Use string type without enum modification
        notification.setType("ADMIN");
        notification.setCreatedAt(LocalDateTime.now());
        notification.setStudent(null); // Admin notification

        notificationRepository.save(notification);
    }
}