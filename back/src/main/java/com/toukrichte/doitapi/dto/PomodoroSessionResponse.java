package com.toukrichte.doitapi.dto;

import com.toukrichte.doitapi.entity.PomodoroType;
import java.time.LocalDateTime;

public record PomodoroSessionResponse(
        Long id,
        PomodoroType type,
        int durationMinutes,
        LocalDateTime startedAt,
        LocalDateTime completedAt
) {
    public Long getId() { return id; }
    public PomodoroType getType() { return type; }
    public int getDurationMinutes() { return durationMinutes; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}

