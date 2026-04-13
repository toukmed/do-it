package com.toukrichte.doitapi.dto;

import jakarta.validation.constraints.Size;

public record ReflectionRequest(
        @Size(max = 5000, message = "La réflexion ne doit pas dépasser 5000 caractères")
        String reflection
) {
    public String getReflection() { return reflection; }
}

