package com.toukrichte.doitapi.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UserSettingsRequest(
        @Min(value = 1, message = "La durée minimum est de 1 minute")
        @Max(value = 120, message = "La durée maximum est de 120 minutes")
        int pomodoroDuration,

        @Min(value = 1, message = "La durée minimum est de 1 minute")
        @Max(value = 60, message = "La durée maximum est de 60 minutes")
        int shortBreakDuration,

        @Min(value = 1, message = "La durée minimum est de 1 minute")
        @Max(value = 60, message = "La durée maximum est de 60 minutes")
        int longBreakDuration
) {
    public int getPomodoroDuration() { return pomodoroDuration; }
    public int getShortBreakDuration() { return shortBreakDuration; }
    public int getLongBreakDuration() { return longBreakDuration; }
}

