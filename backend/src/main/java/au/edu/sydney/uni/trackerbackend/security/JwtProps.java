package au.edu.sydney.uni.trackerbackend.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "backend.jwt")
public record JwtProps(String issuer, String secret, long accessTtlSeconds, long refreshTtlSeconds) {}
