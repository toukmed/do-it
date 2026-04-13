package com.toukrichte.doitapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MilestoneRequest(
        @NotBlank(message = "Le titre du jalon est requis")
        @Size(max = 255, message = "Le titre ne doit pas dépasser 255 caractères")
        String title,
        boolean completed
) {
    public String getTitle() { return title; }
    public boolean isCompleted() { return completed; }
}

