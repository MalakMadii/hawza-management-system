package com.example.hawza.service;

import com.example.hawza.dto.EmailAttachment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromEmail;



    public EmailService(JavaMailSender mailSender, @Value("${spring.mail.username}") String fromEmail) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;

    }
    public void sendEmail(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    public void sendEmail(String to, String subject, String content,
                          List<EmailAttachment> attachments) throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);

        // Add attachments
        for (EmailAttachment attachment : attachments) {
            helper.addAttachment(
                    attachment.getFilename(),
                    new ByteArrayResource(attachment.getData())
            );
        }

        mailSender.send(message);
    }

    public void sendSimpleMessage(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
    public List<EmailAttachment> processAttachments(MultipartFile[] attachments) throws IOException {
        if (attachments == null || attachments.length == 0) {
            return Collections.emptyList();
        }

        List<EmailAttachment> emailAttachments = new ArrayList<>();
        for (MultipartFile file : attachments) {
            if (!file.isEmpty()) {
                EmailAttachment attachment = new EmailAttachment(
                        file.getOriginalFilename(),
                        file.getBytes(),
                        file.getContentType()
                );
                emailAttachments.add(attachment);
            }
        }
        return emailAttachments;
    }
}
