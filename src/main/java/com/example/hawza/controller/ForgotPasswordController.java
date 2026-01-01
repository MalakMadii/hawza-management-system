package com.example.hawza.controller;

import com.example.hawza.model.PasswordResetRequest;
import com.example.hawza.model.PasswordResetToken;
import com.example.hawza.service.EmailService;
import com.example.hawza.service.PasswordResetTokenService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.UUID;

@Controller
public class ForgotPasswordController {

    private final PasswordResetTokenService tokenService;
    private final EmailService emailService;

    public ForgotPasswordController(PasswordResetTokenService tokenService, EmailService emailService) {
        this.tokenService = tokenService;
        this.emailService = emailService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm(Model model) {
        model.addAttribute("emailModel", new PasswordResetRequest());
        return "forgotPassword";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@ModelAttribute("emailModel") PasswordResetRequest request, Model model) {
        String email = request.getEmail();
        String token = UUID.randomUUID().toString();
        tokenService.createPasswordResetToken(email, token);

        String resetUrl = "http://localhost:8080/reset-password?token=" + token;
        emailService.sendEmail(email, "إعادة تعيين كلمة المرور", "لإعادة تعيين كلمة المرور، اضغط على الرابط: " + resetUrl);

        model.addAttribute("message", "تم إرسال رابط إعادة تعيين كلمة المرور إلى بريدك الإلكتروني.");
        return "forgotPassword";
    }
}
