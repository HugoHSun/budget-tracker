package au.edu.sydney.uni.trackerbackend.auth.controller;

import au.edu.sydney.uni.trackerbackend.auth.dto.LoginReq;
import au.edu.sydney.uni.trackerbackend.auth.dto.RefreshReq;
import au.edu.sydney.uni.trackerbackend.auth.dto.RegisterReq;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.security.JwtService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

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
            var principal = (UserDetails) result.getPrincipal();

            String accessToken = jwtService.generateAccessToken(principal);
            String refreshToken = jwtService.generateRefreshToken(principal.getUsername());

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
        String email;
        try {
            email = jwtService.extractEmail(token);
        } catch (Exception e) {
            return ResponseEntity.status(401)
                .body(Map.of("error", "INVALID_TOKEN", "message", "Malformed or unverifiable token"));
        }

        if (!jwtService.isRefreshTokenValid(token, email)) {
            return ResponseEntity.status(401)
                .body(Map.of("error", "TOKEN_INVALID_OR_EXPIRED", "message", "Refresh token invalid or expired"));
        }

        var userOpt = userRepo.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401)
                .body(Map.of("error", "USER_NOT_FOUND", "message", "User no longer exists"));
        }

        UserDetails principal = org.springframework.security.core.userdetails.User
            .withUsername(email)
            .password(userOpt.get().getPasswordHash())
            .roles("USER")
            .build();

        String newAccess = jwtService.generateAccessToken(principal);
        return ResponseEntity.ok(Map.of("accessToken", newAccess));
    }

    @SecurityRequirement(name = "bearer-jwt")
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal UserDetails user) {
        return Map.of("email", user.getUsername());
    }
}
