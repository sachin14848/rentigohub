package com.rentigohub.common.dto;

import lombok.Data;

@Data
public class ErrorDetails {
    private String code;        // Business-specific error code
    private String message;     // Developer-readable message
    private String reason;      // Optional detailed cause
}