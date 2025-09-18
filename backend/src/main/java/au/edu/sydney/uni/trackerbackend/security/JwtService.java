package au.edu.sydney.uni.trackerbackend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import jakarta.annotation.PostConstruct;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

@Component
public class JwtService {

    private final JwtProps props;
    private SecretKey key;

    public JwtService(JwtProps props) {
        this.props = props;
    }

    @PostConstruct
    void init() {
        this.key = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
    }

    /* ===============================
       Creation
       =============================== */

    /** Create a short-lived access token for a user. */
    public String generateAccessToken(UserDetails principal) {
        var now = Instant.now();
        return Jwts.builder()
            .issuer(props.issuer())
            .subject(principal.getUsername()) // email
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(props.accessTtlSeconds())))
            .claim("typ", "access")
            .signWith(key, Jwts.SIG.HS256)
            .compact();
    }

    /** Create a long-lived refresh token. */
    public String generateRefreshToken(String email) {
        var now = Instant.now();

        return Jwts.builder()
            .issuer(props.issuer())
            .subject(email)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(props.refreshTtlSeconds())))
            .claim("typ", "refresh")
            .id(UUID.randomUUID().toString()) // unique ID (helps later for revocation/rotation)
            .signWith(key, Jwts.SIG.HS256)
            .compact();
    }

    private <T> T extractClaim(String token, Function<Claims, T> extractor) {
        return extractor.apply(extractAllClaims(token));
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    /** Extract email (subject) from a token. */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /** When does the token expire. */
    public Instant getExpiry(String token) {
        return extractClaim(token, Claims::getExpiration).toInstant();
    }

    /** Get our custom type (access vs refresh). */
    public String getType(String token) {
        Object v = extractAllClaims(token).get("typ");
        return v == null ? "" : v.toString();
    }

    public boolean isAccessToken(String token) { return "access".equals(getType(token)); }
    public boolean isRefreshToken(String token) { return "refresh".equals(getType(token)); }

    /** Validate access token: email matches user and not expired. */
    public boolean isAccessTokenValid(String token, UserDetails user) {
        return isAccessToken(token)
            && user.getUsername().equals(extractEmail(token))
            && !isExpired(token);
    }

    /** Validate refresh token: email matches and not expired. */
    public boolean isRefreshTokenValid(String token, String email) {
        return isRefreshToken(token)
            && email.equals(extractEmail(token))
            && !isExpired(token);
    }

    private boolean isExpired(String token) {
        return getExpiry(token).isBefore(Instant.now());
    }
}
