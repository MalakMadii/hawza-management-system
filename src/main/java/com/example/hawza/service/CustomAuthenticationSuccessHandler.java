package com.example.hawza.service;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.util.Collection;

public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        // Log the authorities to debug
        System.out.println("User Authorities: ");
        authorities.forEach(auth -> System.out.println(auth.getAuthority()));

        for (GrantedAuthority authority : authorities) {
            String role = authority.getAuthority();  // Get the role as a String
            switch (role) {
                case "ROLE_Admin":
                    response.sendRedirect("/admin/dashboard");
                    return;
                case "ROLE_Student":
                    response.sendRedirect("/student/dashboard");
                    return;
                case "ROLE_Teacher":
                    response.sendRedirect("/teacher/dashboard");
                    return;
            }
        }

        // Default fallback (if no valid role is found)
        response.sendRedirect("/");
    }

}
