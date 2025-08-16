package com.rentigohub.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommonResponseDto<T> {

    private int statusCode;        // HTTP status code (e.g., 200, 400)
    private String message;        // General success/failure message
    private boolean success;       // true = success, false = error
    private T data;                // Actual response data if success
    private ErrorDetails error;    // Optional error info if failure
    private String timestamp;      // ISO 8601 timestamp
    private String path;           // Request URI path

}