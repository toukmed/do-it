package com.toukrichte.doitapi.dto;

import com.toukrichte.doitapi.entity.PomodoroType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PomodoroSessionRequest(
        @NotNull(message = "Le type est requis")
        PomodoroType type,

        @Min(value = 1, message = "La durée minimum est de 1 minute")
        int durationMinutes
) {
    public PomodoroType getType() { return type; }
    public int getDurationMinutes() { return durationMinutes; }
}

