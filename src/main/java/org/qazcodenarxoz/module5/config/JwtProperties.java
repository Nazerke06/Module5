package org.qazcodenarxoz.module5.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String privateKeyLocation,
        String publicKeyLocation,
        Duration ttl
) {
}

