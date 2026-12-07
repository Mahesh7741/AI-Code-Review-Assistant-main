//package com.aicodereviewer.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    private static final String[] PUBLIC_ENDPOINTS = {
//            "/v1/**",
//            "/webhooks/**",
//            "/actuator/health",
//            "/actuator/info",
//            "/swagger-ui/**",
//            "/swagger-ui.html",
//            "/v3/api-docs/**",
//            "/h2-console/**"
//    };
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//            .csrf(csrf -> csrf
//                .ignoringRequestMatchers("/webhooks/**", "/h2-console/**"))
//            .sessionManagement(session ->
//                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//            .authorizeHttpRequests(auth -> auth
//                .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
//                .anyRequest().authenticated())
//            .headers(headers -> headers.frameOptions(fo -> fo.sameOrigin())); // H2 console
//
//        return http.build();
//    }
//}
