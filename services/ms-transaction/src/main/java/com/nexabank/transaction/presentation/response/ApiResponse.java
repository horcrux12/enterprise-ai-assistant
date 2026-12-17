package com.nexabank.transaction.presentation.response;

import java.time.Clock;
import java.time.Instant;

public record ApiResponse<T>(boolean success, String code, String message, T data, Instant timestamp) {
    public static <T> ApiResponse<T> success(String message, T data, Clock clock) {
        return new ApiResponse<>(true, "SUCCESS", message, data, clock.instant());
    }

    public static <T> ApiResponse<T> error(String code, String message, T data, Clock clock) {
        return new ApiResponse<>(false, code, message, data, clock.instant());
    }
}
