package com.toukrichte.doitapi.dto;

import com.toukrichte.doitapi.entity.SourceType;

import java.time.LocalDateTime;

public record LearningSourceResponse(
        Long id,
        SourceType sourceType,
        String value,
        LocalDateTime createdAt
) {
    public Long getId() { return id; }
    public SourceType getSourceType() { return sourceType; }
    public String getValue() { return value; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static LearningSourceResponseBuilder builder() { return new LearningSourceResponseBuilder(); }

    public static class LearningSourceResponseBuilder {
        private Long id;
        private SourceType sourceType;
        private String value;
        private LocalDateTime createdAt;

        public LearningSourceResponseBuilder id(Long id) { this.id = id; return this; }
        public LearningSourceResponseBuilder sourceType(SourceType sourceType) { this.sourceType = sourceType; return this; }
        public LearningSourceResponseBuilder value(String value) { this.value = value; return this; }
        public LearningSourceResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public LearningSourceResponse build() {
            return new LearningSourceResponse(id, sourceType, value, createdAt);
        }
    }
}

