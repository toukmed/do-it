package com.toukrichte.doitapi.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LearningDigestResponse(
        Long id,
        Long topicId,
        String topicName,
        LocalDate digestDate,
        String content,
        String reflection,
        LocalDateTime generatedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Long getId() { return id; }
    public Long getTopicId() { return topicId; }
    public String getTopicName() { return topicName; }
    public LocalDate getDigestDate() { return digestDate; }
    public String getContent() { return content; }
    public String getReflection() { return reflection; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static LearningDigestResponseBuilder builder() { return new LearningDigestResponseBuilder(); }

    public static class LearningDigestResponseBuilder {
        private Long id;
        private Long topicId;
        private String topicName;
        private LocalDate digestDate;
        private String content;
        private String reflection;
        private LocalDateTime generatedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public LearningDigestResponseBuilder id(Long id) { this.id = id; return this; }
        public LearningDigestResponseBuilder topicId(Long topicId) { this.topicId = topicId; return this; }
        public LearningDigestResponseBuilder topicName(String topicName) { this.topicName = topicName; return this; }
        public LearningDigestResponseBuilder digestDate(LocalDate digestDate) { this.digestDate = digestDate; return this; }
        public LearningDigestResponseBuilder content(String content) { this.content = content; return this; }
        public LearningDigestResponseBuilder reflection(String reflection) { this.reflection = reflection; return this; }
        public LearningDigestResponseBuilder generatedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; return this; }
        public LearningDigestResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public LearningDigestResponseBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public LearningDigestResponse build() {
            return new LearningDigestResponse(id, topicId, topicName, digestDate, content, reflection, generatedAt, createdAt, updatedAt);
        }
    }
}

