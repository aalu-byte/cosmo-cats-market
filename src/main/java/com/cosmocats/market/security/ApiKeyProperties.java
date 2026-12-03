package com.cosmocats.market.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "cosmocats.security")
public record ApiKeyProperties(List<Station> stations, List<String> revokedKeys) {

    public ApiKeyProperties {
        stations = stations == null ? List.of() : List.copyOf(stations);
        revokedKeys = revokedKeys == null ? List.of() : List.copyOf(revokedKeys);
    }

    public record Station(String key, String name, String role) {
    }
}