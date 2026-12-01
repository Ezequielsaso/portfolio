package com.dataflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public record RegisterRequest(@NotBlank @Size(max = 100) String name,
                                  @Email @NotBlank String email,
                                  @Size(min = 6, max = 100) String password) {}
    public record LoginRequest(@Email @NotBlank String email,
                               @NotBlank String password) {}
    public record AuthResponse(String token, String name, String email, String role) {}
}
