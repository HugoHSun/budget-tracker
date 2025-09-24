package au.edu.sydney.uni.trackerbackend.security;

import java.util.Set;

public record AuthUser(Long id, Set<String> roles) {}
