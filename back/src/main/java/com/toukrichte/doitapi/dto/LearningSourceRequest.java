package com.toukrichte.doitapi.dto;

import com.toukrichte.doitapi.entity.SourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LearningSourceRequest(
        @NotNull(message = "Le type de source est requis")
        SourceType sourceType,

        @NotBlank(message = "La valeur de la source est requise")
        String value
) {
    public SourceType getSourceType() { return sourceType; }
    public String getValue() { return value; }
}

