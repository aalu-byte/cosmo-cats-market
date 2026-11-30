package com.cosmocats.market.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Slf4j
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-API-Key";

    private final ApiKeyProperties properties;
    private final AuthenticationEntryPoint entryPoint;

    public ApiKeyAuthenticationFilter(ApiKeyProperties properties, AuthenticationEntryPoint entryPoint) {
        this.properties = properties;
        this.entryPoint = entryPoint;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String apiKey = request.getHeader(HEADER);

        // 1) ключа нема взагалі
        if (apiKey == null || apiKey.isBlank()) {
            reject(request, response, "Missing API key");
            return;
        }

        // 2) ключ у чорній дірі (відкликаний)
        for (String revoked : properties.revokedKeys()) {
            if (sameKey(revoked, apiKey)) {
                log.warn("Revoked API key used for {}", request.getRequestURI());
                reject(request, response, "API key revoked");
                return;
            }
        }

        // 3) шукаємо станцію якій належить ключ
        ApiKeyProperties.Station station = null;
        for (ApiKeyProperties.Station s : properties.stations()) {
            if (sameKey(s.key(), apiKey)) {
                station = s;
                break;
            }
        }
        if (station == null) {
            reject(request, response, "Invalid API key");
            return;
        }

        // 4) ключ правильний запам'ятовуємо хто і з якою роллю
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                station.name(), null, List.of(new SimpleGrantedAuthority("ROLE_" + station.role())));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        log.info("{} requested {}", station.name(), request.getRequestURI());
        chain.doFilter(request, response);
    }

    private void reject(HttpServletRequest request, HttpServletResponse response, String reason)
            throws IOException, ServletException {
        entryPoint.commence(request, response, new BadCredentialsException(reason));
    }

    // порівняння за однаковий час щоб не вгадували ключ по символу
    private boolean sameKey(String expected, String given) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                given.getBytes(StandardCharsets.UTF_8));
    }
}