package com.toukrichte.doitapi.repository;

import com.toukrichte.doitapi.entity.TodoOccurrence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TodoOccurrenceRepository extends JpaRepository<TodoOccurrence, Long> {
    List<TodoOccurrence> findByTodoIdOrderByOccurrenceDateDesc(Long todoId);
    List<TodoOccurrence> findByTodoIdAndOccurrenceDateBetween(Long todoId, LocalDate startDate, LocalDate endDate);
    List<TodoOccurrence> findByOccurrenceDateAndIsCompletedIsNull(LocalDate date);
    Optional<TodoOccurrence> findByTodoIdAndOccurrenceDate(Long todoId, LocalDate date);
    List<TodoOccurrence> findByTodoIdAndOccurrenceDateAfterAndIsCompletedIsNull(Long todoId, LocalDate date);
}

