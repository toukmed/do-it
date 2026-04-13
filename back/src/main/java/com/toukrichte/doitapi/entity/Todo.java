package com.toukrichte.doitapi.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "todos")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Todo extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TodoStatus status = TodoStatus.TODO;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Criticality criticality = Criticality.MEDIUM;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "estimated_duration")
    private Integer estimatedDuration; // in minutes

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecurrenceType recurrenceType = RecurrenceType.NONE;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "todo_recurrence_days", joinColumns = @JoinColumn(name = "todo_id"))
    @Column(name = "day_of_week")
    private Set<Integer> recurrenceDays = new HashSet<>(); // 1-7: Mon-Sun

    @Column(name = "recurrence_end_date")
    private LocalDate recurrenceEndDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "todo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Milestone> milestones = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinTable(
        name = "todo_labels",
        joinColumns = @JoinColumn(name = "todo_id"),
        inverseJoinColumns = @JoinColumn(name = "label_id")
    )
    private Set<Label> labels = new HashSet<>();

    @OneToMany(mappedBy = "todo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TodoOccurrence> occurrences = new ArrayList<>();

    public Todo(Long id, String title, String description, TodoStatus status, LocalDate dueDate, LocalDateTime createdAt, LocalDateTime updatedAt, User user) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status != null ? status : TodoStatus.TODO;
        this.dueDate = dueDate;
        setCreatedAt(createdAt);
        setUpdatedAt(updatedAt);
        this.user = user;
    }


    public static TodoBuilder builder() { return new TodoBuilder(); }

    public static class TodoBuilder {
        private Long id;
        private String title;
        private String description;
        private TodoStatus status = TodoStatus.TODO;
        private LocalDate dueDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private User user;
        private Criticality criticality = Criticality.MEDIUM;
        private LocalDateTime startTime;
        private Integer estimatedDuration;
        private RecurrenceType recurrenceType = RecurrenceType.NONE;
        private Set<Integer> recurrenceDays = new HashSet<>();
        private LocalDate recurrenceEndDate;
        private Set<Label> labels = new HashSet<>();

        public TodoBuilder id(Long id) { this.id = id; return this; }
        public TodoBuilder title(String title) { this.title = title; return this; }
        public TodoBuilder description(String description) { this.description = description; return this; }
        public TodoBuilder status(TodoStatus status) { this.status = status; return this; }
        public TodoBuilder dueDate(LocalDate dueDate) { this.dueDate = dueDate; return this; }
        public TodoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public TodoBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public TodoBuilder user(User user) { this.user = user; return this; }
        public TodoBuilder criticality(Criticality criticality) { this.criticality = criticality; return this; }
        public TodoBuilder startTime(LocalDateTime startTime) { this.startTime = startTime; return this; }
        public TodoBuilder estimatedDuration(Integer estimatedDuration) { this.estimatedDuration = estimatedDuration; return this; }
        public TodoBuilder recurrenceType(RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; return this; }
        public TodoBuilder recurrenceDays(Set<Integer> recurrenceDays) { this.recurrenceDays = recurrenceDays; return this; }
        public TodoBuilder recurrenceEndDate(LocalDate recurrenceEndDate) { this.recurrenceEndDate = recurrenceEndDate; return this; }
        public TodoBuilder labels(Set<Label> labels) { this.labels = labels; return this; }

        public Todo build() {
            Todo todo = new Todo(id, title, description, status, dueDate, createdAt, updatedAt, user);
            todo.criticality = this.criticality;
            todo.startTime = this.startTime;
            todo.estimatedDuration = this.estimatedDuration;
            todo.recurrenceType = this.recurrenceType;
            todo.recurrenceDays = this.recurrenceDays;
            todo.recurrenceEndDate = this.recurrenceEndDate;
            todo.labels = this.labels;
            return todo;
        }
    }
}
