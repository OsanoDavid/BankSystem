package com.example.banksystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        System.out.println(">>> Custom SecurityConfig loaded <<<");

        http
                .csrf(csrf -> csrf.disable()) // Keeps CSRF off for development
                .authorizeHttpRequests(auth -> auth
                        // Allow everyone to see the home page, register, and login
                        .requestMatchers("/", "/register", "/login", "/h2-console/**").permitAll()
                        // Allow access to the dashboard and transactions since we handle session manually in the Controller
                        .requestMatchers("/dashboard", "/transactions", "/deposit", "/withdraw", "/transfer").permitAll()
                        .anyRequest().authenticated()
                )
                // We disable default login because we made our own /login POST mapping in the Controller
                .formLogin(form -> form.disable())
                .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/"));

        // Needed to see the H2 Database console in your browser
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}