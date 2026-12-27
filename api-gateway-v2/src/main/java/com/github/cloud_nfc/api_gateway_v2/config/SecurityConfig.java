package com.github.cloud_nfc.api_gateway_v2.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

import com.github.cloud_nfc.api_gateway_v2.jwt.JwtAuthFilter;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Autowired
    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        return http
            .csrf(csrf -> csrf.disable())

            .authorizeExchange(exchange -> exchange
                .pathMatchers("/signin").permitAll() // allow login
                .anyExchange().authenticated()
            )

            .addFilterAt(jwtAuthFilter, SecurityWebFiltersOrder.AUTHENTICATION)

            .build();
    }
}
