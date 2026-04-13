package com.toukrichte.doitapi.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LearningTopicRequest(
        @NotBlank(message = "Le nom du sujet est requis")
        @Size(max = 255, message = "Le nom ne doit pas dépasser 255 caractères")
        String name,

        @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
        String description,

        @Min(value = 5, message = "L'objectif quotidien doit être d'au moins 5 minutes")
        @Max(value = 120, message = "L'objectif quotidien ne doit pas dépasser 120 minutes")
        int dailyStudyGoalMinutes,

        Boolean active
) {
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getDailyStudyGoalMinutes() { return dailyStudyGoalMinutes; }
    public Boolean getActive() { return active; }
}

