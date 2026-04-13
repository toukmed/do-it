package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.entity.*;
import com.toukrichte.doitapi.repository.TodoOccurrenceRepository;
import com.toukrichte.doitapi.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OccurrenceGeneratorService {

    private final TodoOccurrenceRepository occurrenceRepository;
    private final TodoRepository todoRepository;

    /**
     * Supprime toutes les occurrences futures en attente (> aujourd'hui, non complétées) pour un todo donné,
     * sans régénérer. Utilisé quand la récurrence est désactivée ou pour nettoyer avant régénération.
     */
    @Transactional
    public void deleteFutureOccurrences(Long todoId) {
        List<TodoOccurrence> futureOccurrences =
                occurrenceRepository.findByTodoIdAndOccurrenceDateAfterAndIsCompletedIsNull(todoId, LocalDate.now());
        occurrenceRepository.deleteAll(futureOccurrences);
        log.info("Suppression de {} occurrences futures pour le todo #{}", futureOccurrences.size(), todoId);
    }

    @Transactional
    public void generateOccurrencesForTodo(Long todoId) {
        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new RuntimeException("Todo not found"));

        if (todo.getRecurrenceType() == RecurrenceType.NONE) {
            return; // No occurrences to generate
        }

        // Delete future pending occurrences (keep past ones for history)
        deleteFutureOccurrences(todoId);

        // Generate occurrences for the next 3 months
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusMonths(3);

        List<TodoOccurrence> occurrences = new ArrayList<>();

        switch (todo.getRecurrenceType()) {
            case DAILY:
                generateDailyOccurrences(todo, startDate, endDate, occurrences);
                break;
            case WEEKLY:
                generateWeeklyOccurrences(todo, startDate, endDate, occurrences);
                break;
            case MONTHLY:
                generateMonthlyOccurrences(todo, startDate, endDate, occurrences);
                break;
            case CUSTOM_DAYS:
                generateCustomDayOccurrences(todo, startDate, endDate, occurrences);
                break;
            default:
                break;
        }

        occurrences.forEach(occurrenceRepository::save);
        log.info("Generated {} occurrences for todo #{}", occurrences.size(), todoId);
    }

    private void generateDailyOccurrences(Todo todo, LocalDate startDate, LocalDate endDate, List<TodoOccurrence> occurrences) {
        LocalDate current = startDate;
        while (current.isBefore(endDate) && (todo.getRecurrenceEndDate() == null || current.isBefore(todo.getRecurrenceEndDate()))) {
            occurrences.add(new TodoOccurrence(todo, current));
            current = current.plusDays(1);
        }
    }

    private void generateWeeklyOccurrences(Todo todo, LocalDate startDate, LocalDate endDate, List<TodoOccurrence> occurrences) {
        if (todo.getRecurrenceDays().isEmpty()) {
            return; // Need at least one day for weekly
        }
        LocalDate current = startDate;
        while (current.isBefore(endDate) && (todo.getRecurrenceEndDate() == null || current.isBefore(todo.getRecurrenceEndDate()))) {
            int dayOfWeek = current.getDayOfWeek().getValue(); // 1 = Monday, 7 = Sunday
            if (todo.getRecurrenceDays().contains(dayOfWeek)) {
                occurrences.add(new TodoOccurrence(todo, current));
            }
            current = current.plusDays(1);
        }
    }

    private void generateMonthlyOccurrences(Todo todo, LocalDate startDate, LocalDate endDate, List<TodoOccurrence> occurrences) {
        LocalDate current = startDate;
        while (current.isBefore(endDate) && (todo.getRecurrenceEndDate() == null || current.isBefore(todo.getRecurrenceEndDate()))) {
            occurrences.add(new TodoOccurrence(todo, current));
            current = current.plusMonths(1);
        }
    }

    private void generateCustomDayOccurrences(Todo todo, LocalDate startDate, LocalDate endDate, List<TodoOccurrence> occurrences) {
        if (todo.getRecurrenceDays().isEmpty()) {
            return; // Need at least one day selected
        }
        LocalDate current = startDate;
        while (current.isBefore(endDate) && (todo.getRecurrenceEndDate() == null || current.isBefore(todo.getRecurrenceEndDate()))) {
            int dayOfWeek = current.getDayOfWeek().getValue(); // 1 = Monday, 7 = Sunday
            if (todo.getRecurrenceDays().contains(dayOfWeek)) {
                occurrences.add(new TodoOccurrence(todo, current));
            }
            current = current.plusDays(1);
        }
    }
}

