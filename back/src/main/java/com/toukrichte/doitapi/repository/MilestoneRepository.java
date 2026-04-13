package com.toukrichte.doitapi.repository;

import com.toukrichte.doitapi.entity.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    List<Milestone> findByTodoIdOrderByCreatedAtAsc(Long todoId);
    Optional<Milestone> findByIdAndTodoId(Long id, Long todoId);
}

