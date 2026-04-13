package com.toukrichte.doitapi.repository;

import com.toukrichte.doitapi.entity.LearningSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningSourceRepository extends JpaRepository<LearningSource, Long> {
    List<LearningSource> findByTopicId(Long topicId);
}

