// controller/AuthController.java
package com.roboadvisor.controller;

import com.roboadvisor.dto.ApiResponse;
import com.roboadvisor.dto.AuthResponse;
import com.roboadvisor.dto.LoginRequest;
import com.roboadvisor.dto.UserDTO;
import com.roboadvisor.entity.User;
import com.roboadvisor.security.JwtUtil;
import com.roboadvisor.service.BehavioralAnalysisService;
import com.roboadvisor.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final BehavioralAnalysisService behavioralAnalysisService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        Optional<User> userOptional = userService.findByEmail(loginRequest.getEmail());

        if (userOptional.isEmpty() || !userService.validatePassword(loginRequest.getPassword(), userOptional.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid credentials", HttpStatus.UNAUTHORIZED));
        }

        User user = userOptional.get();
        String token = jwtUtil.generateToken(user.getEmail());
        UserDTO userDTO = UserDTO.fromEntity(user);

        AuthResponse authResponse = new AuthResponse(token, userDTO);
        return ResponseEntity.ok(ApiResponse.success(authResponse, "Login successful"));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDTO>> register(@Valid @RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);

            // Create behavioral profile for new user
            behavioralAnalysisService.createBehavioralProfile(createdUser);

            UserDTO userDTO = UserDTO.fromEntity(createdUser);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(userDTO, "User registered successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage(), HttpStatus.BAD_REQUEST));
        }
    }
}