
package com.example.hawza.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContactFormDto {

    @NotBlank(message = "الاسم الكامل مطلوب")
    @Size(max = 100, message = "يجب ألا يتجاوز الاسم 100 حرف")
    private String name;

    @NotBlank(message = "البريد الإلكتروني مطلوب")
    @Email(message = "يجب أن يكون البريد الإلكتروني صالحاً")
    @Size(max = 100, message = "يجب ألا يتجاوز البريد الإلكتروني 100 حرف")
    private String email;

    @Size(max = 20, message = "يجب ألا يتجاوز رقم الهاتف 20 رقماً")
    private String phone;

    @NotBlank(message = "موضوع الرسالة مطلوب")
    @Size(max = 50, message = "يجب ألا يتجاوز الموضوع 50 حرف")
    private String subject;

    @NotBlank(message = "نص الرسالة مطلوب")
    @Size(max = 2000, message = "يجب ألا تتجاوز الرسالة 2000 حرف")
    private String message;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}