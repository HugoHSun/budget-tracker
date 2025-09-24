package au.edu.sydney.uni.trackerbackend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JwtService {

    public enum TokenType { ACCESS, REFRESH }

    private static final String C_ROLES = "roles";
    private static final String C_TYPE  = "t";    // "ACCESS" | "REFRESH"
    private static final String C_EMAIL = "email";

    private final JwtProps props;
    private SecretKey key;
    private JwtParser parser;

    public JwtService(JwtProps props) {
        this.props = props;
    }

    @PostConstruct
    void init() {
        this.key = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
        this.parser = Jwts.parser()
            .verifyWith(key)
            .requireIssuer(props.issuer())  // stronger validation
            .build();
    }

    /** Create a short-lived access token for a user. */
    public String generateAccessToken(long userId, String email, Set<String> roles) {
        var now = Instant.now();
        return Jwts.builder()
            .issuer(props.issuer())
            .subject(String.valueOf(userId)) // DB ID as subject
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(props.accessTtlSeconds())))
            .claim(C_TYPE, TokenType.ACCESS.name())
            .claim(C_EMAIL, email)
            .claim(C_ROLES, roles == null ? List.of() : List.copyOf(roles))
            .signWith(key, Jwts.SIG.HS256)
            .compact();
    }

    /** Create a long-lived refresh token. */
    public String generateRefreshToken(long userId, String email) {
        var now = Instant.now();

        return Jwts.builder()
            .issuer(props.issuer())
            .subject(String.valueOf(userId))
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(props.refreshTtlSeconds())))
            .id(UUID.randomUUID().toString()) // jti: handy for rotation/revocation
            .claim(C_TYPE, TokenType.REFRESH.name())
            .claim(C_EMAIL, email)
            .signWith(key, Jwts.SIG.HS256)
            .compact();
    }

    private <T> T extractClaim(String token, Function<Claims, T> extractor) {
        return extractor.apply(extractAllClaims(token));
    }

    private Claims extractAllClaims(String token) {
        return parser.parseSignedClaims(token).getPayload();
    }

    private boolean isExpired(Claims c) {
        return c.getExpiration().toInstant().isBefore(Instant.now());
    }

    private TokenType tokenType(Claims c) {
        String raw = c.get(C_TYPE, String.class);
        if (raw == null) throw new IllegalStateException("Missing token type claim");
        return TokenType.valueOf(raw);
    }

    /** True if signature/issuer ok, not expired, and type == ACCESS. */
    public boolean validateAccess(String token) {
        try {
            Claims c = extractAllClaims(token);
            return tokenType(c) == TokenType.ACCESS && !isExpired(c);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** True if signature/issuer ok, not expired, and type == REFRESH. */
    public boolean validateRefresh(String token) {
        try {
            Claims c = extractAllClaims(token);
            return tokenType(c) == TokenType.REFRESH && !isExpired(c);
        } catch (RuntimeException e) {
            return false;
        }
    }

    public long extractUserId(String token) {
        return extractClaim(token, c -> Long.parseLong(c.getSubject()));
    }

    public Optional<String> extractEmail(String token) {
        return Optional.ofNullable(extractClaim(token, c -> c.get(C_EMAIL, String.class)));
    }

    /** Roles as a Set<String>. Empty set if absent. */
    public Set<String> extractRoles(String token) {
        return extractClaim(token, cs -> {
            List<?> raw = cs.get(C_ROLES, List.class);
            if (raw == null) return Set.of();
            return raw.stream().map(String::valueOf).collect(Collectors.toUnmodifiableSet());
        });
    }
}
