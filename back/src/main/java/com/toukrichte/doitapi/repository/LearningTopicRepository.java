package com.toukrichte.doitapi.repository;

import com.toukrichte.doitapi.entity.LearningTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LearningTopicRepository extends JpaRepository<LearningTopic, Long> {
    List<LearningTopic> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<LearningTopic> findByActiveTrue();
    Optional<LearningTopic> findByIdAndUserId(Long id, Long userId);
}

