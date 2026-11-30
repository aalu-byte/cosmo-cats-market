package com.cosmocats.market.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Slf4j
@Configuration
@Profile("no-auth")
@EnableWebSecurity
public class NoAuthSecurityConfiguration {

    @Bean
    SecurityFilterChain noAuthSecurityFilterChain(HttpSecurity http) throws Exception {
        log.warn("Profile 'no-auth' is active: authentication is DISABLED. Use it only for local development!");

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}