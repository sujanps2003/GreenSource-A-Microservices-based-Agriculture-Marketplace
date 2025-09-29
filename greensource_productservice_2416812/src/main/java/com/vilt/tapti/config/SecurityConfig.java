package com.vilt.tapti.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.vilt.tapti.exceptions.CustomAccessDeniedHandler;
import com.vilt.tapti.exceptions.CustomAuthenticationEntryPoint;


@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter,
                          CustomAccessDeniedHandler accessDeniedHandler,
                          CustomAuthenticationEntryPoint authenticationEntryPoint) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.accessDeniedHandler = accessDeniedHandler;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

// below is for JWT checking - 
	@Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
            	    // Public GET endpoints
            	    .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/farmer/**", "/api/products/*").permitAll()
            	    .requestMatchers(HttpMethod.PUT, "/api/products/*/reduce-stock").permitAll()
            	    // Only farmers can create/update/delete
            	    .requestMatchers(HttpMethod.POST, "/api/products").hasRole("FARMER")
            	    .requestMatchers(HttpMethod.PUT, "/api/products/*").hasRole("FARMER")
            	    .requestMatchers(HttpMethod.DELETE, "/api/products/*").hasRole("FARMER")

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