package com.toukrichte.doitapi.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "learning_topics")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LearningTopic extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "daily_study_goal_minutes", nullable = false)
    private int dailyStudyGoalMinutes = 15;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LearningSource> sources = new ArrayList<>();

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LearningDigest> digests = new ArrayList<>();

    public LearningTopic(String name, String description, int dailyStudyGoalMinutes, User user) {
        this.name = name;
        this.description = description;
        this.dailyStudyGoalMinutes = dailyStudyGoalMinutes;
        this.user = user;
    }

    public static LearningTopicBuilder builder() { return new LearningTopicBuilder(); }

    public static class LearningTopicBuilder {
        private Long id;
        private String name;
        private String description;
        private int dailyStudyGoalMinutes = 15;
        private boolean active = true;
        private User user;

        public LearningTopicBuilder id(Long id) { this.id = id; return this; }
        public LearningTopicBuilder name(String name) { this.name = name; return this; }
        public LearningTopicBuilder description(String description) { this.description = description; return this; }
        public LearningTopicBuilder dailyStudyGoalMinutes(int mins) { this.dailyStudyGoalMinutes = mins; return this; }
        public LearningTopicBuilder active(boolean active) { this.active = active; return this; }
        public LearningTopicBuilder user(User user) { this.user = user; return this; }

        public LearningTopic build() {
            LearningTopic t = new LearningTopic(name, description, dailyStudyGoalMinutes, user);
            t.id = this.id;
            t.active = this.active;
            return t;
        }
    }
}

