package com.toukrichte.doitapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Le nom d'utilisateur est requis")
        @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit faire entre 3 et 50 caractères")
        String username,

        @NotBlank(message = "L'email est requis")
        @Email(message = "L'email doit être valide")
        String email,

        @NotBlank(message = "Le mot de passe est requis")
        @Size(min = 6, max = 100, message = "Le mot de passe doit faire au moins 6 caractères")
        String password
) {
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
}
