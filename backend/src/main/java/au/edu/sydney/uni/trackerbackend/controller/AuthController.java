package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.ErrorRes;
import au.edu.sydney.uni.trackerbackend.model.User;
import au.edu.sydney.uni.trackerbackend.model.UserGoalThresholdPolicy;
import au.edu.sydney.uni.trackerbackend.repository.UserGoalThresholdPolicyRepository;
import au.edu.sydney.uni.trackerbackend.repository.UserRepository;
import au.edu.sydney.uni.trackerbackend.security.AuthUser;
import au.edu.sydney.uni.trackerbackend.security.JwtService;
import au.edu.sydney.uni.trackerbackend.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepo;
    private final UserGoalThresholdPolicyRepository policyRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    // reads application(-dev).properties; `:true` is the default if the key is missing
    @Value("${backend.auth.refresh-cookie.secure:true}")
    private boolean refreshCookieSecure;

    private static final String REFRESH_COOKIE_NAME = "rt";
    private static final String REFRESH_COOKIE_PATH = "/api/auth"; // narrow scope
    private static final Duration REFRESH_COOKIE_MAX_AGE = Duration.ofDays(7);

    public record RegisterReq(
        @Email @NotBlank String email,
        @NotBlank @Size(min = 1, max = 60) String firstName,
        @NotBlank @Size(min = 1, max = 60) String lastName,
        @NotBlank
        @Size(min = 8, max = 100)
        @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@#$%^&*(),.?;\":{}|<>/\\[\\]\\\\/''])[A-Za-z\\d!@#$%^&*(),.?;\":{}|<>/\\[\\]\\\\/'']{8,}$",
            message = "Password must be at least 8 characters long, contain one uppercase letter, one lowercase letter, one digit, and one special character."
        )
        String password
    ) {}

    public record LoginReq(
        @Email @NotBlank String email,
        @NotBlank String password
    ) {}

    @Schema(description = "Public view of a user")
    public record UserRes(
        @Schema(example = "42") Long id,
        @Schema(example = "john@example.com") String email,
        @Schema(example = "John") String firstName,
        @Schema(example = "Cena") String lastName,
        @Schema(example = "John Cena") String name,
        @Schema(example = "[\"USER\"]") Set<String> roles
    ) {}

    @Schema(description = "Register response payload")
    public record RegisterRes(
        @Schema(description = "Newly created user") UserRes user
    ) {}

    @Schema(description = "Login success payload")
    public record LoginRes(
        @Schema(description = "Short-lived JWT for Authorization header") String accessToken,
        @Schema(description = "Authenticated user profile") UserRes user
    ) {}

    public record RefreshRes(String accessToken) {}

    @Operation(
        summary = "Register a new account",
        description = "Creates a user and returns the created user. The `Location` header points to `/api/auth/me`."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Created",
            headers = {
                @Header(
                    name = "Location",
                    description = "Canonical location of the current-user resource",
                    schema = @Schema(type = "string", example = "/api/auth/me")
                )
            },
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = RegisterRes.class)
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Email already in use",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorRes.class),
                examples = @ExampleObject(value = "{\"error\":\"EMAIL_TAKEN\",\"message\":\"Email already in use\"}")
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Validation error",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorRes.class),
                examples = @ExampleObject(value = "{\"error\":\"VALIDATION_ERROR\",\"message\":\"email: must be a well-formed email address\"}")
            )
        )
    })
    @SecurityRequirements(value = {})
    @PostMapping("/register")
    @Transactional
    public ResponseEntity<RegisterRes> register(@Valid @RequestBody RegisterReq req) {
        if (userRepo.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }

        var u = new User();
        u.setEmail(req.email());
        u.setFirstName(req.firstName());
        u.setLastName(req.lastName());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        userRepo.save(u);

        var policy = new UserGoalThresholdPolicy();
        policy.setUser(u);
        policy.setPolicyVersion(1);
        policy.setThresholds(new ArrayList<>(List.of(25, 50, 75, 100)));
        policyRepo.save(policy);

        RegisterRes body = new RegisterRes(toUserRes(u, Set.of("USER")));
        return ResponseEntity.created(URI.create("/api/auth/me")).body(body);
    }

    @Operation(summary = "Login with email & password")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK",
            content = @Content(schema = @Schema(implementation = LoginRes.class))),
        @ApiResponse(responseCode = "401", description = "Invalid credentials",
            content = @Content(schema = @Schema(implementation = ErrorRes.class)))
    })
    @SecurityRequirements(value = {})
    @PostMapping("/login")
    public ResponseEntity<LoginRes> login(@Valid @RequestBody LoginReq req) {
        Authentication result = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.email(), req.password())
        );
        var principal = (LoginUser) result.getPrincipal();

        // 1) Build tokens
        String accessToken = jwtService.generateAccessToken(
            principal.getId(), principal.getRoles());
        String refreshToken = jwtService.generateRefreshToken(principal.getId());

        // 2) HttpOnly refresh cookie (XSS-resistant)
        String setCookie = ResponseCookie.from(REFRESH_COOKIE_NAME, refreshToken)
            .httpOnly(true)
            .secure(refreshCookieSecure)
            .sameSite("Lax")
            .path(REFRESH_COOKIE_PATH) // limit cookie scope
            .maxAge(REFRESH_COOKIE_MAX_AGE)
            .build()
            .toString();

        // 3) Fetch full user for names and consistent roles view
        var u = userRepo.findById(principal.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        var userRes = toUserRes(u, principal.getRoles());

        // 4) Return typed body + Set-Cookie header
        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, setCookie)
            .body(new LoginRes(accessToken, userRes));
    }

    @Operation(summary = "Refresh access token using HttpOnly cookie")
    @SecurityRequirements(value = {})
    @PostMapping("/refresh")
    public ResponseEntity<RefreshRes> refresh(
        @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken
    ) {
        if (refreshToken == null || !jwtService.validateRefresh(refreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token invalid or expired");
        }

        long userId = jwtService.extractUserId(refreshToken);

        // rotate the refresh token on every refresh
        String rotatedRefresh = jwtService.generateRefreshToken(userId);

        // Build the HttpOnly cookie. `secure` comes from application(-dev).properties.
        String setCookie = ResponseCookie.from(REFRESH_COOKIE_NAME, rotatedRefresh)
            .httpOnly(true)
            .secure(refreshCookieSecure)
            .sameSite("Lax")
            .path(REFRESH_COOKIE_PATH)
            .maxAge(REFRESH_COOKIE_MAX_AGE)
            .build()
            .toString();

        // TODO: fetch actual roles from DB if/when you store them (kept simple here)
        Set<String> roles = Set.of("USER");
        String newAccess = jwtService.generateAccessToken(userId, roles);
        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, setCookie)
            .body(new RefreshRes(newAccess));
    }

    @Operation(summary = "Logout current session by clearing refresh cookie")
    @SecurityRequirements(value = {})
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        String clearCookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
            .httpOnly(true)
            .secure(refreshCookieSecure)
            .sameSite("Lax")
            .path(REFRESH_COOKIE_PATH)
            .maxAge(0)
            .build()
            .toString();

        return ResponseEntity.noContent()
            .header(HttpHeaders.SET_COOKIE, clearCookie)
            .build();
    }

    @GetMapping("/me")
    public UserRes me(@AuthenticationPrincipal AuthUser me) {
        var u = userRepo.findById(me.id())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return toUserRes(u, me.roles());
    }

    public static UserRes toUserRes(User u, Set<String> roles) {
        String fullName = u.getFirstName() + " " + u.getLastName();
        return new UserRes(
            u.getId(),
            u.getEmail(),
            u.getFirstName(),
            u.getLastName(),
            fullName,
            roles
        );
    }
}
