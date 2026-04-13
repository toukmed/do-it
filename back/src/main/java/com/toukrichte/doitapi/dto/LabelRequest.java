package com.toukrichte.doitapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LabelRequest(
        @NotBlank(message = "Le nom du label est requis")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String name,

        @NotBlank(message = "La couleur est requise")
        @Size(min = 7, max = 7, message = "La couleur doit être au format #RRGGBB")
        String color
) {
    public String getName() { return name; }
    public String getColor() { return color; }
}

