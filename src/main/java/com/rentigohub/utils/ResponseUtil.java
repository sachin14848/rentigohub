package com.rentigohub.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentigohub.common.dto.CommonResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

import java.io.IOException;
import java.io.PrintWriter;

public class ResponseUtil {
    private ResponseUtil() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    public static <T> ResponseEntity<CommonResponseDto<T>> buildCreatedResponse(
            T data, String message, HttpServletRequest request) {
        CommonResponseDto<T> res = new CommonResponseDto<>();
        res.setStatusCode(HttpStatus.CREATED.value());
        res.setSuccess(true);
        res.setMessage(message);
        res.setData(data);
        res.setError(null);
        res.setTimestamp(java.time.Instant.now().toString());
        res.setPath(request.getRequestURI());
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    public static <T> ResponseEntity<CommonResponseDto<T>> buildSuccessResponse(
            T data, String message, HttpServletRequest request) {
        CommonResponseDto<T> res = new CommonResponseDto<>();
        res.setStatusCode(HttpStatus.OK.value());
        res.setSuccess(true);
        res.setMessage(message);
        res.setData(data);
        res.setError(null);
        res.setTimestamp(java.time.Instant.now().toString());
        res.setPath(request.getRequestURI());
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    public static <T> ResponseEntity<CommonResponseDto<T>> buildErrorResponseWithMessage(
            String errorMessage, HttpStatus statusCode, HttpServletRequest request) {
        CommonResponseDto<T> res = new CommonResponseDto<>();
        res.setData(null);
        res.setSuccess(false);
        res.setMessage(errorMessage);
        res.setPath(request.getRequestURI());
        res.setStatusCode(statusCode.value());
        res.setTimestamp(java.time.Instant.now().toString());
        return new ResponseEntity<>(res, statusCode);
    }

    public static <T> ResponseEntity<CommonResponseDto<T>> buildErrorResponseWithMessage(
            String errorMessage, HttpStatus statusCode, WebRequest request) {
        CommonResponseDto<T> res = new CommonResponseDto<>();
        res.setData(null);
        res.setSuccess(false);
        res.setMessage(errorMessage);
        res.setPath(request.getContextPath());
        res.setStatusCode(statusCode.value());
        res.setTimestamp(java.time.Instant.now().toString());
        return new ResponseEntity<>(res, statusCode);
    }

    public static void handleException(HttpServletRequest request, HttpServletResponse response, String message, HttpStatus status) throws IOException {
        try {
            response.setStatus(status.value()); // or any other appropriate status
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            CommonResponseDto<Object> errorResponse = CommonResponseDto.builder().data(null)
                    .success(false)
                    .statusCode(status.value())
                    .message(message)
                    .path(request.getRequestURI())
                    .build();
            String json = new ObjectMapper().writeValueAsString(errorResponse);

            PrintWriter writer = response.getWriter();
            writer.write(json);
            writer.flush();
        } catch (IOException ex) {
            System.out.println("[JwtAccessTokenFilter:handleException] Error while writing response: " + ex.getMessage());
        }
    }
}
