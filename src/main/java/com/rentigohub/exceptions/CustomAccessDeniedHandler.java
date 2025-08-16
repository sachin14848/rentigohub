package com.rentigohub.exceptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentigohub.common.dto.CommonResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) {
        try {
            CommonResponseDto<Void> commonResponse = new CommonResponseDto<>();
            commonResponse.setMessage("Access Denied: " + accessDeniedException.getMessage());
            commonResponse.setSuccess(false);
            commonResponse.setStatusCode(HttpServletResponse.SC_FORBIDDEN); // 403 Forbidden
//            commonResponse.setErrorMessages("You do not have permission to access this resource.");
            commonResponse.setData(null);

            // Set the HTTP response headers and status code
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);

            // Write the response as JSON
            response.getWriter().write(objectMapper.writeValueAsString(commonResponse));
        } catch (Exception e) {
            log.info("Error writing response : {} ", e.getMessage());
        }
    }
}
