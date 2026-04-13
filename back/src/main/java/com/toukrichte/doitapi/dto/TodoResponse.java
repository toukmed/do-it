package com.toukrichte.doitapi.dto;

import com.toukrichte.doitapi.entity.Criticality;
import com.toukrichte.doitapi.entity.RecurrenceType;
import com.toukrichte.doitapi.entity.TodoStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record TodoResponse(
        Long id,
        String title,
        String description,
        TodoStatus status,
        LocalDate dueDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<MilestoneResponse> milestones,
        int progressPercentage,
        Criticality criticality,
        LocalDateTime startTime,
        Integer estimatedDuration,
        RecurrenceType recurrenceType,
        Set<Integer> recurrenceDays,
        LocalDate recurrenceEndDate,
        Set<LabelResponse> labels,
        List<TodoOccurrenceResponse> occurrences
) {
    public TodoResponse {
        milestones = milestones != null ? List.copyOf(milestones) : List.of();
        labels = labels != null ? Set.copyOf(labels) : Set.of();
        occurrences = occurrences != null ? List.copyOf(occurrences) : List.of();
    }

        public Long getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public TodoStatus getStatus() { return status; }
        public LocalDate getDueDate() { return dueDate; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public LocalDateTime getUpdatedAt() { return updatedAt; }
        public List<MilestoneResponse> getMilestones() { return milestones; }
        public int getProgressPercentage() { return progressPercentage; }
        public Criticality getCriticality() { return criticality; }
        public LocalDateTime getStartTime() { return startTime; }
        public Integer getEstimatedDuration() { return estimatedDuration; }
        public RecurrenceType getRecurrenceType() { return recurrenceType; }
        public Set<Integer> getRecurrenceDays() { return recurrenceDays; }
        public LocalDate getRecurrenceEndDate() { return recurrenceEndDate; }
        public Set<LabelResponse> getLabels() { return labels; }
        public List<TodoOccurrenceResponse> getOccurrences() { return occurrences; }

    public static TodoResponseBuilder builder() { return new TodoResponseBuilder(); }

    public static class TodoResponseBuilder {
        private Long id;
        private String title;
        private String description;
        private TodoStatus status;
        private LocalDate dueDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<MilestoneResponse> milestones = new ArrayList<>();
        private int progressPercentage;
        private Criticality criticality;
        private LocalDateTime startTime;
        private Integer estimatedDuration;
        private RecurrenceType recurrenceType;
        private Set<Integer> recurrenceDays = new HashSet<>();
        private LocalDate recurrenceEndDate;
        private Set<LabelResponse> labels = new HashSet<>();
        private List<TodoOccurrenceResponse> occurrences = new ArrayList<>();

        public TodoResponseBuilder id(Long id) { this.id = id; return this; }
        public TodoResponseBuilder title(String title) { this.title = title; return this; }
        public TodoResponseBuilder description(String description) { this.description = description; return this; }
        public TodoResponseBuilder status(TodoStatus status) { this.status = status; return this; }
        public TodoResponseBuilder dueDate(LocalDate dueDate) { this.dueDate = dueDate; return this; }
        public TodoResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public TodoResponseBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public TodoResponseBuilder milestones(List<MilestoneResponse> milestones) { this.milestones = milestones; return this; }
        public TodoResponseBuilder progressPercentage(int progressPercentage) { this.progressPercentage = progressPercentage; return this; }
        public TodoResponseBuilder criticality(Criticality criticality) { this.criticality = criticality; return this; }
        public TodoResponseBuilder startTime(LocalDateTime startTime) { this.startTime = startTime; return this; }
        public TodoResponseBuilder estimatedDuration(Integer estimatedDuration) { this.estimatedDuration = estimatedDuration; return this; }
        public TodoResponseBuilder recurrenceType(RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; return this; }
        public TodoResponseBuilder recurrenceDays(Set<Integer> recurrenceDays) { this.recurrenceDays = recurrenceDays; return this; }
        public TodoResponseBuilder recurrenceEndDate(LocalDate recurrenceEndDate) { this.recurrenceEndDate = recurrenceEndDate; return this; }
        public TodoResponseBuilder labels(Set<LabelResponse> labels) { this.labels = labels; return this; }
        public TodoResponseBuilder occurrences(List<TodoOccurrenceResponse> occurrences) { this.occurrences = occurrences; return this; }

        public TodoResponse build() {
            return new TodoResponse(id, title, description, status, dueDate, createdAt, updatedAt, milestones, progressPercentage,
                    criticality, startTime, estimatedDuration, recurrenceType, recurrenceDays, recurrenceEndDate, labels, occurrences);
        }
    }
}

