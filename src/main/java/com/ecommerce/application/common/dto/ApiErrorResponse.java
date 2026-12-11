package com.ecommerce.application.common.dto;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        int status,
        String code,
        String message,
        String path,
        Instant timestamp,
        Map<String, String> fieldErrors
) {
}