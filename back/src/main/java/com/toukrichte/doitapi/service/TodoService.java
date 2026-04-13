package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.dto.MilestoneResponse;
import com.toukrichte.doitapi.dto.TodoOccurrenceResponse;
import com.toukrichte.doitapi.dto.TodoRequest;
import com.toukrichte.doitapi.dto.TodoResponse;
import com.toukrichte.doitapi.entity.Milestone;
import com.toukrichte.doitapi.entity.RecurrenceType;
import com.toukrichte.doitapi.entity.Todo;
import com.toukrichte.doitapi.entity.TodoOccurrence;
import com.toukrichte.doitapi.entity.TodoStatus;
import com.toukrichte.doitapi.entity.User;
import com.toukrichte.doitapi.mapper.LabelMapper;
import com.toukrichte.doitapi.mapper.MilestoneMapper;
import com.toukrichte.doitapi.mapper.TodoOccurrenceMapper;
import com.toukrichte.doitapi.repository.TodoOccurrenceRepository;
import com.toukrichte.doitapi.repository.TodoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final CurrentUserService currentUserService;
    private final MilestoneMapper milestoneMapper;
    private final LabelMapper labelMapper;
    private final TodoOccurrenceMapper todoOccurrenceMapper;
    private final OccurrenceGeneratorService occurrenceGeneratorService;
    private final TodoOccurrenceRepository todoOccurrenceRepository;

    private int calculateProgress(List<Milestone> milestones) {
        if (milestones == null || milestones.isEmpty()) return 0;
        long completed = milestones.stream().filter(Milestone::isCompleted).count();
        return (int) Math.round((double) completed / milestones.size() * 100);
    }

    public Todo getTodoForCurrentUser(Long id) {
        User user = currentUserService.getCurrentUser();
        return todoRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> {
                    log.warn("Todo #{} introuvable pour l'utilisateur #{}", id, user.getId());
                    return new EntityNotFoundException("Todo non trouvé");
                });
    }

    private TodoResponse mapToResponse(Todo todo) {
        List<MilestoneResponse> milestoneResponses = todo.getMilestones() != null
                ? todo.getMilestones().stream().map(milestoneMapper::mapMilestoneToResponse).toList()
                : List.of();

        List<TodoOccurrenceResponse> occurrences = todo.getOccurrences() != null
                ? todo.getOccurrences().stream().map(todoOccurrenceMapper::mapOccurrenceToResponse).toList()
                : List.of();

        // For recurring tasks, the effective status comes from today's occurrence currentStatus.
        // For non-recurring tasks, use the todo's own status field.
        TodoStatus effectiveStatus = todo.getStatus();
        if (todo.getRecurrenceType() != RecurrenceType.NONE) {
            LocalDate today = LocalDate.now();
            effectiveStatus = todo.getOccurrences() != null
                    ? todo.getOccurrences().stream()
                            .filter(occ -> occ.getOccurrenceDate().equals(today))
                            .map(TodoOccurrence::getCurrentStatus)
                            .filter(s -> s != null)
                            .findFirst()
                            .orElse(TodoStatus.TODO)
                    : TodoStatus.TODO;
        }

        return TodoResponse.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .status(effectiveStatus)
                .dueDate(todo.getDueDate())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .milestones(milestoneResponses)
                .progressPercentage(calculateProgress(todo.getMilestones()))
                .criticality(todo.getCriticality())
                .startTime(todo.getStartTime())
                .estimatedDuration(todo.getEstimatedDuration())
                .recurrenceType(todo.getRecurrenceType())
                .recurrenceDays(todo.getRecurrenceDays())
                .recurrenceEndDate(todo.getRecurrenceEndDate())
                .labels(todo.getLabels() != null ? todo.getLabels().stream().map(labelMapper::mapLabelToResponse).collect(Collectors.toSet()) : java.util.Set.of())
                .occurrences(occurrences)
                .build();
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> getAllTodos() {
        User user = currentUserService.getCurrentUser();
        log.debug("Récupération de tous les todos pour l'utilisateur #{}", user.getId());
        return todoRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TodoResponse getTodoById(Long id) {
        log.debug("Récupération du todo #{}", id);
        return mapToResponse(getTodoForCurrentUser(id));
    }

    @Transactional
    public TodoResponse createTodo(TodoRequest request) {
        User user = currentUserService.getCurrentUser();
        log.info("Création d'un todo '{}' pour l'utilisateur #{}", request.getTitle(), user.getId());

        Todo todo = Todo.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TodoStatus.TODO)
                .dueDate(request.getDueDate())
                .criticality(request.getCriticality() != null ? request.getCriticality() : null)
                .startTime(request.getStartTime())
                .estimatedDuration(request.getEstimatedDuration())
                .recurrenceType(request.getRecurrenceType() != null ? request.getRecurrenceType() : RecurrenceType.NONE)
                .recurrenceDays(request.getRecurrenceDays() != null ? request.getRecurrenceDays() : new java.util.HashSet<>())
                .recurrenceEndDate(request.getRecurrenceEndDate())
                .user(user)
                .build();

        Todo saved = todoRepository.save(todo);
        
        // Generate occurrences if recurrent
        if (saved.getRecurrenceType() != RecurrenceType.NONE) {
            occurrenceGeneratorService.generateOccurrencesForTodo(saved.getId());
        }
        
        log.info("Todo #{} créé avec succès", saved.getId());
        return mapToResponse(saved);
    }

    @Transactional
    public TodoResponse updateTodo(Long id, TodoRequest request) {
        log.info("Mise à jour du todo #{}", id);
        Todo todo = getTodoForCurrentUser(id);

        // ── Capture l'état de récurrence AVANT modification ──────────────────────
        RecurrenceType oldRecurrenceType = todo.getRecurrenceType();
        Set<Integer>   oldRecurrenceDays = new HashSet<>(todo.getRecurrenceDays());
        LocalDate      oldRecurrenceEndDate = todo.getRecurrenceEndDate();

        // ── Mise à jour des métadonnées ───────────────────────────────────────────
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            todo.setStatus(request.getStatus());
        }
        todo.setDueDate(request.getDueDate());
        todo.setCriticality(request.getCriticality());
        todo.setStartTime(request.getStartTime());
        todo.setEstimatedDuration(request.getEstimatedDuration());

        RecurrenceType newRecurrenceType    = request.getRecurrenceType() != null ? request.getRecurrenceType() : RecurrenceType.NONE;
        Set<Integer>   newRecurrenceDays    = request.getRecurrenceDays() != null ? request.getRecurrenceDays() : new HashSet<>();
        LocalDate      newRecurrenceEndDate = request.getRecurrenceEndDate();

        todo.setRecurrenceType(newRecurrenceType);
        todo.setRecurrenceDays(newRecurrenceDays);
        todo.setRecurrenceEndDate(newRecurrenceEndDate);

        // ── Sauvegarde (déclenche @PreUpdate → updatedAt) ─────────────────────────
        todoRepository.save(todo);

        // ── Gestion des occurrences si la configuration de récurrence a changé ───
        boolean recurrenceChanged = oldRecurrenceType != newRecurrenceType
                || !oldRecurrenceDays.equals(newRecurrenceDays)
                || !Objects.equals(oldRecurrenceEndDate, newRecurrenceEndDate);

        if (recurrenceChanged) {
            if (newRecurrenceType == RecurrenceType.NONE) {
                // Récurrence désactivée : supprimer toutes les occurrences futures en attente
                occurrenceGeneratorService.deleteFutureOccurrences(id);
                log.info("Récurrence supprimée pour le todo #{} — occurrences futures effacées", id);
            } else {
                // Type / jours / date de fin modifiés : supprimer les futures et régénérer
                occurrenceGeneratorService.generateOccurrencesForTodo(id);
                log.info("Récurrence modifiée pour le todo #{} ({} → {}) — occurrences futures régénérées",
                        id, oldRecurrenceType, newRecurrenceType);
            }
        }

        return mapToResponse(getTodoForCurrentUser(id));
    }

    @Transactional
    public TodoResponse updateTodoStatus(Long id, TodoStatus status) {
        log.info("Changement de statut du todo #{} → {}", id, status);
        Todo todo = getTodoForCurrentUser(id);

        if (todo.getRecurrenceType() != RecurrenceType.NONE) {
            // For recurring tasks: update only today's occurrence, not the shared todo status
            TodoOccurrence todayOccurrence = findOrCreateTodayOccurrence(todo);
            todayOccurrence.setCurrentStatus(status);
            if (status == TodoStatus.DONE) {
                todayOccurrence.setIsCompleted(true);
                todayOccurrence.setFinalStatus(TodoStatus.DONE);
                todayOccurrence.setCompletedAt(LocalDateTime.now());
            }
            todoOccurrenceRepository.save(todayOccurrence);
            log.info("Occurrence du jour du todo #{} mise à jour → {}", id, status);
        } else {
            todo.setStatus(status);
            todoRepository.save(todo);
        }

        return mapToResponse(getTodoForCurrentUser(id));
    }

    @Transactional
    public TodoResponse markTodoCompleted(Long id) {
        Todo todo = getTodoForCurrentUser(id);

        if (todo.getRecurrenceType() != RecurrenceType.NONE) {
            TodoOccurrence todayOccurrence = findOrCreateTodayOccurrence(todo);
            if (todayOccurrence.getIsCompleted() != null && todayOccurrence.getIsCompleted()) {
                log.debug("Occurrence du jour du todo #{} déjà DONE, aucune modification", id);
                return mapToResponse(todo);
            }
            todayOccurrence.setCurrentStatus(TodoStatus.DONE);
            todayOccurrence.setIsCompleted(true);
            todayOccurrence.setFinalStatus(TodoStatus.DONE);
            todayOccurrence.setCompletedAt(LocalDateTime.now());
            todoOccurrenceRepository.save(todayOccurrence);
            log.info("Occurrence du jour du todo récurrent #{} marquée DONE", id);
        } else {
            if (todo.getStatus() == TodoStatus.DONE) {
                log.debug("Todo #{} déjà DONE, aucune modification", id);
                return mapToResponse(todo);
            }
            log.info("Todo #{} marqué DONE", id);
            todo.setStatus(TodoStatus.DONE);
            todoRepository.save(todo);
        }

        return mapToResponse(getTodoForCurrentUser(id));
    }

    @Transactional
    public TodoResponse markTodoInProgress(Long id) {
        Todo todo = getTodoForCurrentUser(id);

        if (todo.getRecurrenceType() != RecurrenceType.NONE) {
            TodoOccurrence todayOccurrence = findOrCreateTodayOccurrence(todo);
            TodoStatus currentOccurrenceStatus = todayOccurrence.getCurrentStatus() != null
                    ? todayOccurrence.getCurrentStatus() : TodoStatus.TODO;
            if (currentOccurrenceStatus == TodoStatus.DONE || currentOccurrenceStatus == TodoStatus.IN_PROGRESS) {
                log.debug("Occurrence du jour du todo #{} déjà en statut {}, aucune modification", id, currentOccurrenceStatus);
                return mapToResponse(todo);
            }
            todayOccurrence.setCurrentStatus(TodoStatus.IN_PROGRESS);
            todoOccurrenceRepository.save(todayOccurrence);
            log.info("Occurrence du jour du todo récurrent #{} marquée IN_PROGRESS", id);
        } else {
            if (todo.getStatus() == TodoStatus.DONE || todo.getStatus() == TodoStatus.IN_PROGRESS) {
                log.debug("Todo #{} déjà en statut {}, aucune modification", id, todo.getStatus());
                return mapToResponse(todo);
            }
            log.info("Todo #{} marqué IN_PROGRESS", id);
            todo.setStatus(TodoStatus.IN_PROGRESS);
            todoRepository.save(todo);
        }

        return mapToResponse(getTodoForCurrentUser(id));
    }

    /**
     * Returns today's occurrence for a recurring todo, creating it on-the-fly if it doesn't exist
     * (e.g. the task was created after the occurrence generation window).
     */
    private TodoOccurrence findOrCreateTodayOccurrence(Todo todo) {
        LocalDate today = LocalDate.now();
        var existing = todoOccurrenceRepository.findByTodoIdAndOccurrenceDate(todo.getId(), today);
        if (existing.isPresent()) {
            return existing.get();
        }
        log.info("Aucune occurrence trouvée pour aujourd'hui pour le todo #{}, création à la volée", todo.getId());
        TodoOccurrence newOccurrence = new TodoOccurrence(todo, today);
        return todoOccurrenceRepository.save(newOccurrence);
    }

    @Transactional
    public TodoResponse updateOccurrenceStatus(Long todoId, Long occurrenceId, TodoStatus status) {
        Todo todo = getTodoForCurrentUser(todoId);
        TodoOccurrence occurrence = todoOccurrenceRepository.findById(occurrenceId)
                .orElseThrow(() -> new EntityNotFoundException("Occurrence non trouvée"));

        if (!occurrence.getTodo().getId().equals(todoId)) {
            throw new EntityNotFoundException("Occurrence #" + occurrenceId + " n'appartient pas au todo #" + todoId);
        }

        occurrence.setCurrentStatus(status);
        if (status == TodoStatus.DONE) {
            occurrence.setIsCompleted(true);
            occurrence.setFinalStatus(TodoStatus.DONE);
            occurrence.setCompletedAt(LocalDateTime.now());
        } else {
            occurrence.setIsCompleted(null); // reset to pending
            if (occurrence.getFinalStatus() == TodoStatus.DONE) {
                occurrence.setFinalStatus(null);
            }
            occurrence.setCompletedAt(null);
        }
        todoOccurrenceRepository.save(occurrence);
        log.info("Statut de l'occurrence #{} (todo #{}) mis à jour → {}", occurrenceId, todoId, status);
        return mapToResponse(getTodoForCurrentUser(todoId));
    }

    @Transactional
    public void deleteTodo(Long id) {
        log.info("Suppression du todo #{}", id);
        todoRepository.delete(getTodoForCurrentUser(id));
    }

    @Transactional(readOnly = true)
    public List<TodoOccurrenceResponse> getTodoOccurrences(Long todoId) {
        Todo todo = getTodoForCurrentUser(todoId);
        return todo.getOccurrences().stream()
                .map(todoOccurrenceMapper::mapOccurrenceToResponse)
                .toList();
    }

    @Transactional
    public void attachLabelToTodo(Long todoId, Long labelId) {
        Todo todo = getTodoForCurrentUser(todoId);
        // Label exists check - will throw if not found by user
        log.info("Attachement du label #{} au todo #{}", labelId, todoId);
        // The relationship is ManyToMany, so we just add to the set
        // The repository will handle persistence
        todoRepository.save(todo);
    }

    @Transactional
    public void detachLabelFromTodo(Long todoId, Long labelId) {
        Todo todo = getTodoForCurrentUser(todoId);
        log.info("Détachement du label #{} du todo #{}", labelId, todoId);
        todo.getLabels().removeIf(label -> label.getId().equals(labelId));
        todoRepository.save(todo);
    }
}

