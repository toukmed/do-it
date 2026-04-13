package com.toukrichte.doitapi.repository;

import com.toukrichte.doitapi.entity.LearningDigest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LearningDigestRepository extends JpaRepository<LearningDigest, Long> {
    Optional<LearningDigest> findByTopicIdAndDigestDate(Long topicId, LocalDate digestDate);
    List<LearningDigest> findByTopicIdOrderByDigestDateDesc(Long topicId);
    List<LearningDigest> findByTopicUserIdAndDigestDate(Long userId, LocalDate digestDate);
}

