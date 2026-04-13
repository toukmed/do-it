package com.toukrichte.doitapi.repository;

import com.toukrichte.doitapi.entity.PomodoroSession;
import com.toukrichte.doitapi.entity.PomodoroType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PomodoroSessionRepository extends JpaRepository<PomodoroSession, Long> {
    List<PomodoroSession> findByUserIdOrderByStartedAtDesc(Long userId);
}

