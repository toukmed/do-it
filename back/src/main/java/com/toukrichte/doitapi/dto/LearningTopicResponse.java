package com.toukrichte.doitapi.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record LearningTopicResponse(
        Long id,
        String name,
        String description,
        int dailyStudyGoalMinutes,
        boolean active,
        List<LearningSourceResponse> sources,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public LearningTopicResponse {
        sources = sources != null ? List.copyOf(sources) : List.of();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getDailyStudyGoalMinutes() { return dailyStudyGoalMinutes; }
    public boolean isActive() { return active; }
    public List<LearningSourceResponse> getSources() { return sources; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static LearningTopicResponseBuilder builder() { return new LearningTopicResponseBuilder(); }

    public static class LearningTopicResponseBuilder {
        private Long id;
        private String name;
        private String description;
        private int dailyStudyGoalMinutes;
        private boolean active;
        private List<LearningSourceResponse> sources = new ArrayList<>();
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public LearningTopicResponseBuilder id(Long id) { this.id = id; return this; }
        public LearningTopicResponseBuilder name(String name) { this.name = name; return this; }
        public LearningTopicResponseBuilder description(String description) { this.description = description; return this; }
        public LearningTopicResponseBuilder dailyStudyGoalMinutes(int mins) { this.dailyStudyGoalMinutes = mins; return this; }
        public LearningTopicResponseBuilder active(boolean active) { this.active = active; return this; }
        public LearningTopicResponseBuilder sources(List<LearningSourceResponse> sources) { this.sources = sources; return this; }
        public LearningTopicResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public LearningTopicResponseBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public LearningTopicResponse build() {
            return new LearningTopicResponse(id, name, description, dailyStudyGoalMinutes, active, sources, createdAt, updatedAt);
        }
    }
}

