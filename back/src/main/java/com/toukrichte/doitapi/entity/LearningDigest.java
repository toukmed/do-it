package com.toukrichte.doitapi.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "learning_digests",
       uniqueConstraints = @UniqueConstraint(columnNames = {"topic_id", "digest_date"}))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LearningDigest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private LearningTopic topic;

    @Column(name = "digest_date", nullable = false)
    private LocalDate digestDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String reflection;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    public LearningDigest(LearningTopic topic, LocalDate digestDate, String content, LocalDateTime generatedAt) {
        this.topic = topic;
        this.digestDate = digestDate;
        this.content = content;
        this.generatedAt = generatedAt;
    }
}

