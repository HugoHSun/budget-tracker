package au.edu.sydney.uni.trackerbackend.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "backend.cors")
public record CorsProps(String allowedOrigins) {}
