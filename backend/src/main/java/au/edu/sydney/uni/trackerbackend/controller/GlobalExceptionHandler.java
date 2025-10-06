package au.edu.sydney.uni.trackerbackend.controller;

import au.edu.sydney.uni.trackerbackend.dto.ErrorRes;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestControllerAdvice(basePackages = "au.edu.sydney.uni.trackerbackend.controller")
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorRes> handleBadCreds(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new ErrorRes("INVALID_CREDENTIALS", "Email or password is incorrect"));
    }

    // 401/404/409/etc thrown via: throw new ResponseStatusException(status, reason)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorRes> handleRSE(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        String code = switch (status) {
            case UNAUTHORIZED -> "TOKEN_INVALID_OR_EXPIRED";
            case NOT_FOUND    -> "NOT_FOUND";
            case CONFLICT     -> "CONFLICT";
            case BAD_REQUEST  -> "BAD_REQUEST";
            default           -> "ERROR";
        };
        String message = ex.getReason() != null ? ex.getReason() : code;
        return ResponseEntity.status(status).body(new ErrorRes(code, message));
    }

    // 400: @Valid body failed (e.g., missing/invalid fields)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRes> handleValidation(MethodArgumentNotValidException ex) {
        // Keep it simple: show the first field error; can expand to a list later
        var first = ex.getBindingResult().getFieldErrors().stream().findFirst();
        String msg = first.map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
            .orElse("Validation failed");
        return ResponseEntity.badRequest().body(new ErrorRes("VALIDATION_ERROR", msg));
    }

    // 403: authenticated but not allowed
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorRes> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(new ErrorRes("FORBIDDEN", "You do not have permission to perform this action"));
    }

    // 400: malformed JSON/body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRes> handleBadJson(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ErrorRes("MALFORMED_JSON", "Request body is invalid or unreadable"));
    }

    @ExceptionHandler(JpaSystemException.class)
    public ResponseEntity<ErrorRes> handleJpaSystemException(JpaSystemException ex) {
        Throwable root = ex.getRootCause();
        String message = root != null ? root.getMessage() : ex.getMessage();

        System.out.printf("JPA SYSTEM EXCEPTION - ROOT MESSAGE: %s%n", message);

        // Check if it’s your trigger message
        if ((message != null && message.contains("Category budget sum")) || (message != null && message.contains("New total budget amount"))) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorRes("BUSINESS_RULE_VIOLATION", message));
        }

        // Fallback: internal server error
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorRes("INTERNAL_SERVER_ERROR", "Database operation failed: " + message));
    }

    // 500: last-resort fallback
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRes> handleAny(Exception ex, HttpServletRequest req) {
        String uri = req.getRequestURI();
        log.error("Unhandled exception on {} {}: {}", req.getMethod(), uri, ex.toString(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorRes("INTERNAL_ERROR", "An unexpected error occurred"));
    }
}
