package com.example.hawza.service;


import com.example.hawza.model.PasswordResetToken;
import com.example.hawza.model.User;
import com.example.hawza.repository.PasswordResetTokenRepository;
import com.example.hawza.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(PasswordResetTokenRepository tokenRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean validateToken(String token) {
        Optional<PasswordResetToken> resetToken = tokenRepository.findByToken(token);
        return resetToken.isPresent() && resetToken.get().getExpiryDate().isAfter(LocalDateTime.now());
    }

    public boolean updatePassword(String token, String newPassword) {
        Optional<PasswordResetToken> resetToken = tokenRepository.findByToken(token);
        if (resetToken.isEmpty()) return false; // التوكن غير موجود

        PasswordResetToken tokenData = resetToken.get();
        Optional<User> user = userRepository.findByEmail(tokenData.getEmail());
        if (user.isEmpty()) return false; // المستخدم غير موجود

        User updatedUser = user.get();
        updatedUser.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(updatedUser);

        tokenRepository.delete(tokenData); // حذف التوكن بعد الاستخدام

        return userRepository.findByEmail(tokenData.getEmail()).isPresent(); // تأكيد نجاح التحديث
    }



}
