package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.security.JwtAuthFilter;
import au.edu.sydney.uni.trackerbackend.security.JwtService;
import au.edu.sydney.uni.trackerbackend.security.LoginUser;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public record RegisterReq(
        @Email @NotBlank String email,
        @NotBlank @Size(min = 2, max = 60) String firstName,
        @NotBlank @Size(min = 2, max = 60) String lastName,
        @NotBlank @Size(min = 6, max = 100) String password
    ) {}

    public record LoginReq(
        @Email @NotBlank String email,
        @NotBlank String password
    ) {}

    public record RefreshReq(@NotBlank String refreshToken) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterReq req) {
        if (userRepo.existsByEmail(req.email())) {
            return ResponseEntity.status(409)
                .body(Map.of("error", "EMAIL_TAKEN", "message", "Email already in use"));
        }

        var u = new User();
        u.setEmail(req.email());
        u.setFirstName(req.firstName());
        u.setLastName(req.lastName());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        userRepo.save(u);

        return ResponseEntity.created(URI.create("/api/auth/me")).build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginReq req) {
        try {
            Authentication result = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password())
            );
            var principal = (LoginUser) result.getPrincipal();

            String accessToken = jwtService.generateAccessToken(
                principal.getId(), principal.getUsername(), principal.getRoles());
            String refreshToken = jwtService.generateRefreshToken(principal.getId(), principal.getUsername());

            return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "user", Map.of("email", principal.getUsername())
            ));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401)
                .body(Map.of("error", "INVALID_CREDENTIALS", "message", "Email or password is incorrect"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshReq req) {
        String token = req.refreshToken();

        if (!jwtService.validateRefresh(token)) {
            return ResponseEntity.status(401)
                .body(Map.of("error", "TOKEN_INVALID_OR_EXPIRED", "message", "Refresh token invalid or expired"));
        }

        long userId = jwtService.extractUserId(token);
        String email = jwtService.extractEmail(token).orElseGet(() ->
            userRepo.findById(userId).map(User::getEmail).orElse(null)
        );

        Set<String> roles = Set.of("USER");

        String newAccess = jwtService.generateAccessToken(userId, email, roles);
        return ResponseEntity.ok(Map.of("accessToken", newAccess));
    }

    @SecurityRequirement(name = "bearer-jwt")
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal JwtAuthFilter.AuthUser me) {
        var u = userRepo.findById(me.id())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String fullName = u.getFirstName() + " " + u.getLastName();

        return Map.of(
            "id",        me.id(),
            "email",     me.email(),
            "firstName", u.getFirstName(),
            "lastName",  u.getLastName(),
            "name",      fullName,
            "roles",     me.roles()
        );
    }
}
