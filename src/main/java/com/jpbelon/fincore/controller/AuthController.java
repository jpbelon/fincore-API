package com.jpbelon.fincore.controller;

import com.jpbelon.fincore.domain.User;
import com.jpbelon.fincore.dto.request.RegisterRequest;
import com.jpbelon.fincore.dto.response.UserResponse;
import com.jpbelon.fincore.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(
        name = "Authentication",
        description = "Authentication operations"
)
public class AuthController {

    private final AuthService authService;

    public AuthController(
            AuthService authService
    ) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Register user",
            description = "Creates a new user account."
    )
    @ApiResponse(
            responseCode = "201",
            description = "User registered successfully"
    )
    @ApiResponse(
            responseCode = "409",
            description = "Email already registered"
    )
    public ResponseEntity<UserResponse> register(
            @Valid
            @RequestBody
            RegisterRequest request
    ) {

        User user = authService.register(
                request.email(),
                request.password()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UserResponse.from(user));
    }
}