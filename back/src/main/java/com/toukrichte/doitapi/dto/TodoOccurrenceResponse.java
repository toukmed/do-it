package com.toukrichte.doitapi.dto;

import com.toukrichte.doitapi.entity.TodoStatus;
import java.time.LocalDate;

public record TodoOccurrenceResponse(
        Long id,
        LocalDate occurrenceDate,
        Boolean isCompleted,
        TodoStatus finalStatus,
        TodoStatus currentStatus
) {
    public Long getId() { return id; }
    public LocalDate getOccurrenceDate() { return occurrenceDate; }
    public Boolean getIsCompleted() { return isCompleted; }
    public TodoStatus getFinalStatus() { return finalStatus; }
    public TodoStatus getCurrentStatus() { return currentStatus; }

    public static TodoOccurrenceResponseBuilder builder() { return new TodoOccurrenceResponseBuilder(); }

    public static class TodoOccurrenceResponseBuilder {
        private Long id;
        private LocalDate occurrenceDate;
        private Boolean isCompleted;
        private TodoStatus finalStatus;
        private TodoStatus currentStatus;

        public TodoOccurrenceResponseBuilder id(Long id) { this.id = id; return this; }
        public TodoOccurrenceResponseBuilder occurrenceDate(LocalDate occurrenceDate) { this.occurrenceDate = occurrenceDate; return this; }
        public TodoOccurrenceResponseBuilder isCompleted(Boolean isCompleted) { this.isCompleted = isCompleted; return this; }
        public TodoOccurrenceResponseBuilder finalStatus(TodoStatus finalStatus) { this.finalStatus = finalStatus; return this; }
        public TodoOccurrenceResponseBuilder currentStatus(TodoStatus currentStatus) { this.currentStatus = currentStatus; return this; }

        public TodoOccurrenceResponse build() {
            return new TodoOccurrenceResponse(id, occurrenceDate, isCompleted, finalStatus, currentStatus);
        }
    }
}

