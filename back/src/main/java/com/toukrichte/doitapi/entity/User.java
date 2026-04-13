package com.toukrichte.doitapi.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Todo> todos = new ArrayList<>();

    @Column(name = "pomodoro_duration", nullable = false)
    private int pomodoroDuration = 25;

    @Column(name = "short_break_duration", nullable = false)
    private int shortBreakDuration = 5;

    @Column(name = "long_break_duration", nullable = false)
    private int longBreakDuration = 15;

    public User(Long id, String username, String email, String password, LocalDateTime createdAt, LocalDateTime updatedAt, List<Todo> todos, int pomodoroDuration, int shortBreakDuration, int longBreakDuration) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        setCreatedAt(createdAt);
        setUpdatedAt(updatedAt);
        this.todos = todos != null ? todos : new ArrayList<>();
        this.pomodoroDuration = pomodoroDuration;
        this.shortBreakDuration = shortBreakDuration;
        this.longBreakDuration = longBreakDuration;
    }


    public static UserBuilder builder() { return new UserBuilder(); }

    public static class UserBuilder {
        private Long id;
        private String username;
        private String email;
        private String password;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<Todo> todos = new ArrayList<>();
        private int pomodoroDuration = 25;
        private int shortBreakDuration = 5;
        private int longBreakDuration = 15;

        public UserBuilder id(Long id) { this.id = id; return this; }
        public UserBuilder username(String username) { this.username = username; return this; }
        public UserBuilder email(String email) { this.email = email; return this; }
        public UserBuilder password(String password) { this.password = password; return this; }
        public UserBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public UserBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public UserBuilder todos(List<Todo> todos) { this.todos = todos; return this; }
        public UserBuilder pomodoroDuration(int pomodoroDuration) { this.pomodoroDuration = pomodoroDuration; return this; }
        public UserBuilder shortBreakDuration(int shortBreakDuration) { this.shortBreakDuration = shortBreakDuration; return this; }
        public UserBuilder longBreakDuration(int longBreakDuration) { this.longBreakDuration = longBreakDuration; return this; }
        public User build() {
            return new User(id, username, email, password, createdAt, updatedAt, todos, pomodoroDuration, shortBreakDuration, longBreakDuration);
        }
    }
}
