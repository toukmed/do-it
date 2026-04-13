package com.toukrichte.doitapi.dto;

import com.toukrichte.doitapi.entity.Criticality;
import com.toukrichte.doitapi.entity.RecurrenceType;
import com.toukrichte.doitapi.entity.TodoStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public record TodoRequest(
        @NotBlank(message = "Le titre est requis")
        @Size(max = 255, message = "Le titre ne doit pas dépasser 255 caractères")
        String title,

        @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
        String description,

        TodoStatus status,
        LocalDate dueDate,
        Criticality criticality,
        LocalDateTime startTime,
        Integer estimatedDuration,
        RecurrenceType recurrenceType,
        Set<Integer> recurrenceDays,
        LocalDate recurrenceEndDate
) {
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TodoStatus getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public Criticality getCriticality() { return criticality; }
    public LocalDateTime getStartTime() { return startTime; }
    public Integer getEstimatedDuration() { return estimatedDuration; }
    public RecurrenceType getRecurrenceType() { return recurrenceType; }
    public Set<Integer> getRecurrenceDays() { return recurrenceDays; }
    public LocalDate getRecurrenceEndDate() { return recurrenceEndDate; }
}
