package e_commerce.com.auth.controller;

import e_commerce.com.auth.dto.LoginRequest;
import e_commerce.com.auth.dto.LoginResponse;
import e_commerce.com.auth.dto.RegisterRequest;
import e_commerce.com.auth.dto.RegisterResponse;
import e_commerce.com.auth.service.AuthService;
import e_commerce.com.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @RequestBody RegisterRequest request
    ) {
        RegisterResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                true,
                                "User registered successfully",
                                response
                        )
                );
    }
}