package com.rentigohub.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users")
@Tag(name = "User API", description = "Operations related to users")
public class UserController {

    @Operation(summary = "Get user by ID", description = "Returns user data for given ID")
    @GetMapping("/{id}")
    public ResponseEntity<String> getUser(@PathVariable Long id) {
        // ...
        return ResponseEntity.ok("This is success");
    }
}

