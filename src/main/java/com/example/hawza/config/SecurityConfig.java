package com.example.hawza.config;

import com.example.hawza.service.CustomAuthenticationFailureHandler;
import com.example.hawza.service.CustomAuthenticationSuccessHandler;
import com.example.hawza.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private CustomAuthenticationFailureHandler customAuthenticationFailureHandler;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .sessionManagement(session -> session
                        .sessionFixation().none() // Keep session ID unchanged
                        .maximumSessions(1) // Only allow one active session per user
                        .expiredUrl("/login?expired") // Redirect to log in if session expires
                )
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/about/contact").permitAll()
                        .requestMatchers("/", "/login","/add-class","/edit-class/{id}","/update-class/{id}","/delete-class/{id}","/add-level","/edit-level/{id}","/update-level/{id}","/delete-level/{id}", "/register-student", "/edit-student/{id}","/update-student/{id}","/delete-student/{id}","/export-students","/register-teacher","/edit-teacher/{id}","/update-teacher/{id}","/delete-teacher/{id}","/export-teachers", "/forgot-password","/subscribe","/reset-password","/about/**", "/css/**", "/js/**", "/images/**").permitAll()  // Allow login and register pages
                        .requestMatchers("/admin/**").hasAuthority("ROLE_Admin")  // Restrict access based on role
                        .requestMatchers("/student/**").hasAuthority("ROLE_Student")
                        .requestMatchers("/teacher/**").hasAuthority("ROLE_Teacher")
                        .requestMatchers("/class-dashboard**").hasAnyAuthority("ROLE_Admin")
                        .requestMatchers("/assign-students-to-class/**").hasAnyAuthority("ROLE_Admin")
                        .requestMatchers("/export-class-students/**").hasAuthority("ROLE_Admin")
                        .requestMatchers("/student/**", "/student-dashboard").hasAuthority("ROLE_Student")
                        .requestMatchers("/teacher/**", "/teacher-dashboard").hasAuthority("ROLE_Teacher")// Added student-dashboard here
                        .requestMatchers("/teacher-class-dashboard/**").hasAuthority("ROLE_Teacher")
                        .requestMatchers("/attendance/**").hasAuthority("ROLE_Teacher")
                        .anyRequest().authenticated()  // All other pages require authentication
                )
                .formLogin(form -> form
                        .loginPage("/login")  // Set custom login page
                        .successHandler(customAuthenticationSuccessHandler())  // Use custom success handler
                        .failureHandler(customAuthenticationFailureHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")  // Redirect to homepage after logout
                        .deleteCookies("JSESSIONID") // Remove session only on logout
                        .permitAll());

        return http.build();
    }
    // Add this bean registration
    @Bean
    public FilterRegistrationBean<SessionFilter> sessionFilter() {
        FilterRegistrationBean<SessionFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SessionFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE); // Execute FIRST
        return registration;
    }


    @Bean
    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
        return new CustomAuthenticationSuccessHandler();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();  // Use BCrypt for password encoding
    }

}
