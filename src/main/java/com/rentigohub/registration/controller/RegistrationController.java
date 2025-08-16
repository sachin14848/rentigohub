package com.rentigohub.registration.controller;

import com.rentigohub.common.dto.CommonResponseDto;
import com.rentigohub.registration.dto.TempUserDto;
import com.rentigohub.registration.dto.TempUserResponseDto;
import com.rentigohub.registration.services.RegistrationService;
import com.rentigohub.utils.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/registration")
@Tag(name = "User Registration", description = "Endpoints for registering and verifying temporary users")
public class RegistrationController {

    private final RegistrationService registrationService;

    @Operation(summary = "Create temporary user", description = "Registers a new temporary user with OTP and basic info.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or validation error")
    })
    @PostMapping("/create")
    public ResponseEntity<CommonResponseDto<TempUserResponseDto>> createUser(@RequestBody @Validated TempUserDto tempUserDto, HttpServletRequest request) {
        TempUserResponseDto response = registrationService.createUser(tempUserDto);
        return ResponseUtil.buildCreatedResponse(response, "User created successfully", request);
    }

    @Operation(summary = "Verify temporary user", description = "Verifies the OTP/token for a temporary user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User verified successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid OTP or verification failed")
    })
    @PostMapping("/verify")
    public ResponseEntity<CommonResponseDto<Void>> verifyUserRegistration(@RequestBody @Validated TempUserDto tempUserDto, HttpServletRequest request) {
        registrationService.verifyUserRegistration(tempUserDto);
        return ResponseUtil.buildSuccessResponse(null, "User verify successfully", request);
    }

    @Operation(
            summary = "Get the most recent TempUser by phone or email",
            description = "Returns the most recent TempUser entry sorted by otpCreatedAt DESC, matched by phone OR email. At least one parameter is required."
    )
    @GetMapping
    public ResponseEntity<CommonResponseDto<TempUserResponseDto>> getTempUserByPhoneOrEmail(
            @Parameter(description = "User's phone number", example = "9876543210")
            @RequestParam(required = false) String phone,

            @Parameter(description = "User's email address", example = "user@example.com")
            @RequestParam(required = false) String email, HttpServletRequest request) {

        if ((phone == null || phone.isBlank()) && (email == null || email.isBlank())) {
            throw new IllegalArgumentException("Either phone or email must be provided.");
        }

        TempUserResponseDto tempUserOpt = registrationService.getUserDetails(email, phone);

        return ResponseUtil.buildSuccessResponse(tempUserOpt, "User details retrieve successful", request);
    }

}
