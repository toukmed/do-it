package com.toukrichte.doitapi.dto;

public record UserSettingsResponse(
        int pomodoroDuration,
        int shortBreakDuration,
        int longBreakDuration
) {
}

