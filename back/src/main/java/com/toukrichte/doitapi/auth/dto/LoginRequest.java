package com.toukrichte.doitapi.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Le nom d'utilisateur est requis")
        String username,

        @NotBlank(message = "Le mot de passe est requis")
        String password
) {
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}
