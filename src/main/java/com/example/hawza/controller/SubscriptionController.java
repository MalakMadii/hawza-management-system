package com.example.hawza.controller;

import com.example.hawza.model.Notification;
import com.example.hawza.repository.NotificationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.hawza.model.Subscription;
import com.example.hawza.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;


@Controller
public class SubscriptionController {

    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private NotificationRepository notificationRepository;


    @PostMapping("/subscribe")
    public String subscribe(@RequestParam("email") String email,
                            RedirectAttributes redirectAttributes) {

        if (subscriptionRepository.existsByEmail(email)) {
            redirectAttributes.addFlashAttribute("error", "هذا البريد الإلكتروني مشترك بالفعل!");
            return "redirect:/";  // Redirect to homepage with error
        }

        Subscription newSubscription = new Subscription(email);
        subscriptionRepository.save(newSubscription);

        Notification notification = new Notification();
        notification.setMessage("اشتراك جديد: " + email);
        notification.setStudent(null);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setType("ADMIN");
        notificationRepository.save(notification);

        redirectAttributes.addFlashAttribute("success", "تم الاشتراك بنجاح");
        return "redirect:/";  // Redirect to homepage with success
    }
}
