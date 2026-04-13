package com.toukrichte.doitapi.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "learning_sources")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LearningSource extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 20)
    private SourceType sourceType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String value;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private LearningTopic topic;

    public LearningSource(SourceType sourceType, String value, LearningTopic topic) {
        this.sourceType = sourceType;
        this.value = value;
        this.topic = topic;
    }
}

