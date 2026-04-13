package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.entity.TodoOccurrence;
import com.toukrichte.doitapi.entity.TodoStatus;
import com.toukrichte.doitapi.repository.TodoOccurrenceRepository;
import com.toukrichte.doitapi.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OccurrenceSchedulerService {

    private final TodoOccurrenceRepository occurrenceRepository;
    private final TodoRepository todoRepository;

    @Scheduled(cron = "0 0 0 * * *", zone = "Europe/Paris")
    @Transactional
    public void closeYesterdayOccurrences() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("Starting daily occurrence close job for {}", yesterday);

        List<TodoOccurrence> pendingOccurrences = occurrenceRepository.findByOccurrenceDateAndIsCompletedIsNull(yesterday);

        for (TodoOccurrence occurrence : pendingOccurrences) {
            // Use currentStatus (per-occurrence live status) if set, otherwise fall back to todo's shared status
            TodoStatus effectiveStatus = occurrence.getCurrentStatus() != null
                    ? occurrence.getCurrentStatus()
                    : occurrence.getTodo().getStatus();

            occurrence.setFinalStatus(effectiveStatus);
            occurrence.setIsCompleted(effectiveStatus == TodoStatus.DONE);
            occurrence.setCompletedAt(LocalDateTime.now());

            // Reset todo status to TODO for next occurrence (only relevant for non-per-occurrence flow)
            occurrence.getTodo().setStatus(TodoStatus.TODO);

            occurrenceRepository.save(occurrence);
            todoRepository.save(occurrence.getTodo());

            log.debug("Closed occurrence for todo #{} on {}: isCompleted={}, finalStatus={}",
                    occurrence.getTodo().getId(), yesterday, occurrence.getIsCompleted(), effectiveStatus);
        }

        log.info("Closed {} occurrences", pendingOccurrences.size());
    }
}

