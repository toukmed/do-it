package com.toukrichte.doitapi.dto;

import java.time.LocalDateTime;

public record LabelResponse(
        Long id,
        String name,
        String color,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getColor() { return color; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static LabelResponseBuilder builder() { return new LabelResponseBuilder(); }

    public static class LabelResponseBuilder {
        private Long id;
        private String name;
        private String color;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public LabelResponseBuilder id(Long id) { this.id = id; return this; }
        public LabelResponseBuilder name(String name) { this.name = name; return this; }
        public LabelResponseBuilder color(String color) { this.color = color; return this; }
        public LabelResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public LabelResponseBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public LabelResponse build() {
            return new LabelResponse(id, name, color, createdAt, updatedAt);
        }
    }
}

