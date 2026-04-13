package com.toukrichte.doitapi.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "todo_occurrences")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TodoOccurrence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "todo_id", nullable = false)
    private Todo todo;

    @Column(name = "occurrence_date", nullable = false)
    private LocalDate occurrenceDate;

    @Column(name = "is_completed")
    private Boolean isCompleted; // null = pending, true = completed, false = missed

    @Enumerated(EnumType.STRING)
    @Column(name = "current_status")
    private TodoStatus currentStatus; // live status for this specific occurrence (independent from parent todo)

    @Enumerated(EnumType.STRING)
    @Column(name = "final_status")
    private TodoStatus finalStatus; // captured status at midnight

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public TodoOccurrence(Todo todo, LocalDate occurrenceDate) {
        this.todo = todo;
        this.occurrenceDate = occurrenceDate;
        this.createdAt = LocalDateTime.now();
    }
}

