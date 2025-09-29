package com.vilt.tapti.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private CustomAuthenticationEntryPoint authenticationEntryPoint;

    @Autowired
    private CustomAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Payment creation - only ADMIN can create payments
                        .requestMatchers(HttpMethod.POST, "/api/payments").hasRole("ADMIN")
                        
                        // Payment viewing - only order owners can view their payments
                        .requestMatchers(HttpMethod.GET, "/api/payments/order/{orderId}").authenticated()
                        
                        // Payment status updates - only ADMIN can update payment status
                        .requestMatchers(HttpMethod.PUT, "/api/payments/*/status").hasRole("ADMIN")
                        
                        // Payment refunds - only ADMIN can refund payments
                        .requestMatchers(HttpMethod.PUT, "/api/payments/*/refund").hasRole("ADMIN")
                        
                        // Get all payments - only ADMIN can view all payments
                        .requestMatchers(HttpMethod.GET, "/api/payments").hasRole("ADMIN")
                        
                        // Get specific payment by ID - only order owner or ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/payments/{id}").authenticated()
                        
                        // Get payments by status - only ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/payments/status/*").hasRole("ADMIN")
                        
                        // Order details endpoint - authenticated users only
                        .requestMatchers(HttpMethod.GET, "/api/payments/order-details/*").authenticated()
                        
                        // Everything else needs authentication
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions -> exceptions
                        .accessDeniedHandler(accessDeniedHandler)         // 403
                        .authenticationEntryPoint(authenticationEntryPoint) // 401
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
