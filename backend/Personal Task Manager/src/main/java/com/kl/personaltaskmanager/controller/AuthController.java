package com.kl.personaltaskmanager.controller;

import com.kl.personaltaskmanager.model.dto.AuthTokensDTO;
import com.kl.personaltaskmanager.model.dto.RefreshRequest;
import com.kl.personaltaskmanager.model.dto.UserCreateDTO;
import com.kl.personaltaskmanager.model.dto.UserDTO;
import com.kl.personaltaskmanager.security.JwtUtil;
import com.kl.personaltaskmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:8081"})
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/signup")
    public ResponseEntity<UserDTO> signup(@Valid @RequestBody UserCreateDTO dto) {
        return ResponseEntity.ok(userService.signup(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserCreateDTO dto) {
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
            );
            String access = jwtUtil.generateToken(dto.getUsername());
            String refresh = jwtUtil.generateRefreshToken(dto.getUsername());
            return ResponseEntity.ok(new AuthTokensDTO(access, refresh));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest req) {
        String token = req.getRefreshToken();
        if (token == null || token.isBlank() || !jwtUtil.validateRefreshToken(token)) {
            return ResponseEntity.status(401).body("Invalid refresh token");
        }
        String username = jwtUtil.getUsernameFromRefreshToken(token);
        String newAccess = jwtUtil.generateToken(username);
        return ResponseEntity.ok(newAccess);
    }
}
