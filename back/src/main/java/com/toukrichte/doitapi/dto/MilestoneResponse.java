package com.toukrichte.doitapi.dto;

import java.time.LocalDateTime;

public record MilestoneResponse(
        Long id,
        String title,
        boolean completed,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static MilestoneResponseBuilder builder() { return new MilestoneResponseBuilder(); }

    public static class MilestoneResponseBuilder {
        private Long id;
        private String title;
        private boolean completed;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public MilestoneResponseBuilder id(Long id) { this.id = id; return this; }
        public MilestoneResponseBuilder title(String title) { this.title = title; return this; }
        public MilestoneResponseBuilder completed(boolean completed) { this.completed = completed; return this; }
        public MilestoneResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public MilestoneResponseBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public MilestoneResponse build() {
            return new MilestoneResponse(id, title, completed, createdAt, updatedAt);
        }
    }
}

