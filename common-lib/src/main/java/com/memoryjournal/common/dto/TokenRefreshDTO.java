package com.memoryjournal.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for token refresh requests.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenRefreshDTO {

    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}