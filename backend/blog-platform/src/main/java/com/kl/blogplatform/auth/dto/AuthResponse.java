package com.kl.blogplatform.auth.dto;

public record AuthResponse(
        String token,
        String username
) {}