package au.edu.sydney.uni.trackerbackend.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshReq(@NotBlank String refreshToken) {}
