package com.rentigohub.common.controller;

import com.rentigohub.common.dto.CommonResponseDto;
import com.rentigohub.exceptions.AuthenticationException;
import com.rentigohub.utils.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.nio.file.AccessDeniedException;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalController {

    /**
     * Handles exceptions when an HTTP request method is not supported by the server.
     *
     * @param ex the exception containing details about the unsupported HTTP method
     * @return a ResponseEntity containing an error message, HTTP status METHOD_NOT_ALLOWED,
     * and a predefined constant message indicating the method is not supported
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<CommonResponseDto<String>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.METHOD_NOT_ALLOWED, request);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<CommonResponseDto<String>> handleMultipartException(MultipartException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage("Invalid file upload (e.g., file too large)", HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<CommonResponseDto<String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s",
                ex.getValue(), ex.getName(), Objects.requireNonNull(ex.getRequiredType()).getSimpleName());
        return ResponseUtil.buildErrorResponseWithMessage(message, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<CommonResponseDto<String>> handleMissingRequestParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage("Required request parameter '" + ex.getParameterName() + "' is missing.", HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<CommonResponseDto<String>> handleAuthenticationError(AuthenticationException ex, WebRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<CommonResponseDto<String>> handleNoHandlerFoundException(NoHandlerFoundException ex, HttpServletRequest request) {
        String message = "Endpoint not found: " + ex.getRequestURL();
        return ResponseUtil.buildErrorResponseWithMessage(message, HttpStatus.NOT_FOUND, request);
    }

    // Handle NoResourceFoundException (missing static resource)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<CommonResponseDto<String>> handleNoResourceFoundException(NoResourceFoundException ex, HttpServletRequest request) {
        String message = "Resource not found: " + ex.getResourcePath();
        return ResponseUtil.buildErrorResponseWithMessage(message, HttpStatus.NOT_FOUND, request);
    }


    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<CommonResponseDto<String>> handleNullPointerException(NullPointerException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<CommonResponseDto<String>> handleMaxSizeException(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage("Upload failed: File size exceeds the maximum allowed limit of " + ex.getMaxUploadSize() + " bytes.", HttpStatus.PAYLOAD_TOO_LARGE, request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<CommonResponseDto<String>> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.UNSUPPORTED_MEDIA_TYPE, request);
    }

    @ExceptionHandler({FileUploadException.class})
    public ResponseEntity<CommonResponseDto<String>> handleFileUploadException(FileUploadException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<CommonResponseDto<String>> handleAccessDeniedException(AccessDeniedException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler({IllegalStateException.class})
    public ResponseEntity<CommonResponseDto<String>> handleIllegalStateException(IllegalStateException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    public ResponseEntity<CommonResponseDto<Object>> handleMissingRequestBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler({IllegalArgumentException.class})
    public ResponseEntity<CommonResponseDto<Object>> handleArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Handles validation exceptions for method arguments and binding errors.
     * This method processes exceptions of type MethodArgumentNotValidException and BindException,
     * extracts validation error details, and constructs a meaningful error response.
     *
     * @param ex the exception to handle, which can be either MethodArgumentNotValidException or BindException
     * @return a ResponseEntity containing a CommonResponseDto with the validation error messages,
     * HTTP status BAD_REQUEST, and a predefined constant message indicating a bad request
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<CommonResponseDto<String>> handleValidationExceptions(Exception ex, HttpServletRequest request) {
        BindingResult result;

        // Determine the type of exception and extract the BindingResult
        if (ex instanceof MethodArgumentNotValidException methodArgumentNotValidException) {
            result = methodArgumentNotValidException.getBindingResult();
        } else if (ex instanceof BindException bindException) {
            result = bindException.getBindingResult();
        } else {
            // Return an error response if the exception type is invalid
            return ResponseUtil.buildErrorResponseWithMessage(
                    "Invalid validation exception type",
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    request
            );
        }

        // Check if there are no validation errors
        if (result.getFieldErrors().isEmpty()) {
            return ResponseUtil.buildErrorResponseWithMessage(
                    "No validation errors found",
                    HttpStatus.BAD_REQUEST,
                    request
            );
        }

        // Construct an error message by concatenating all field errors
        String errorMessage = result.getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining("; "));

        // Return the error response with the constructed error message
        return ResponseUtil.buildErrorResponseWithMessage(
                errorMessage,
                HttpStatus.BAD_REQUEST,
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponseDto<String>> handleGeneralException(Exception ex, HttpServletRequest request) {
        log.info("This is Global Authentication Exception Handler.");
        return ResponseUtil.buildErrorResponseWithMessage(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }
}
