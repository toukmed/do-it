package com.toukrichte.doitapi.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "milestones")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Milestone extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private boolean completed = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "todo_id", nullable = false)
    private Todo todo;

    public Milestone(Long id, String title, boolean completed, LocalDateTime createdAt, LocalDateTime updatedAt, Todo todo) {
        this.id = id;
        this.title = title;
        this.completed = completed;
        setCreatedAt(createdAt);
        setUpdatedAt(updatedAt);
        this.todo = todo;
    }

    public static MilestoneBuilder builder() { return new MilestoneBuilder(); }

    public static class MilestoneBuilder {
        private Long id;
        private String title;
        private boolean completed = false;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Todo todo;

        public MilestoneBuilder id(Long id) { this.id = id; return this; }
        public MilestoneBuilder title(String title) { this.title = title; return this; }
        public MilestoneBuilder completed(boolean completed) { this.completed = completed; return this; }
        public MilestoneBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public MilestoneBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public MilestoneBuilder todo(Todo todo) { this.todo = todo; return this; }
        public Milestone build() {
            return new Milestone(id, title, completed, createdAt, updatedAt, todo);
        }
    }
}

