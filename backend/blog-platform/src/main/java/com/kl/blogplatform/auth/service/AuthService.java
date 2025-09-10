package com.kl.blogplatform.auth.service;

import com.kl.blogplatform.auth.dto.AuthResponse;
import com.kl.blogplatform.auth.dto.LoginRequest;
import com.kl.blogplatform.auth.dto.RegisterRequest;
import com.kl.blogplatform.user.domain.Role;
import com.kl.blogplatform.user.domain.User;
import com.kl.blogplatform.user.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Error: Username is already taken!");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Error: Email is already in use!");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER) // Default role for new users
                .build();

        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        // This line uses the AuthenticationProvider we configured to validate the credentials
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        // If authentication is successful, the principal will be our UserDetails object
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwtToken = jwtProvider.generateToken(userDetails);

        return new AuthResponse(jwtToken, userDetails.getUsername());
    }
}