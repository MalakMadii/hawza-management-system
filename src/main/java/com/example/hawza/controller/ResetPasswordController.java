package com.example.hawza.controller;

import com.example.hawza.service.PasswordResetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ResetPasswordController {

    private final PasswordResetService passwordResetService;

    public ResetPasswordController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam("token") String token, Model model) {
        boolean isValid = passwordResetService.validateToken(token);
        if (!isValid) {
            model.addAttribute("error", "الرابط غير صالح أو منتهي الصلاحية.");
            return "resetPassword";
        }
        model.addAttribute("token", token);
        return "resetPassword";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(
            @RequestParam("token") String token,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "كلمتا المرور غير متطابقتين.");
            return "resetPassword";
        }

        boolean success = passwordResetService.updatePassword(token, newPassword);
        if (success) {
            model.addAttribute("success", "تم إعادة تعيين كلمة المرور بنجاح!");
            return "login";
        } else {
            model.addAttribute("error", "الرابط غير صالح أو منتهي الصلاحية.");
            return "resetPassword";
        }
    }

}
