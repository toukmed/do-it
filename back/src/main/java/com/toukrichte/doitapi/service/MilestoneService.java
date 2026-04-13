package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.dto.MilestoneRequest;
import com.toukrichte.doitapi.dto.MilestoneResponse;
import com.toukrichte.doitapi.entity.Milestone;
import com.toukrichte.doitapi.entity.Todo;
import com.toukrichte.doitapi.mapper.MilestoneMapper;
import com.toukrichte.doitapi.repository.MilestoneRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MilestoneService {

    private final MilestoneRepository milestoneRepository;
    private final TodoService todoService;
    private final MilestoneMapper milestoneMapper;


    @Transactional
    public MilestoneResponse addMilestone(Long todoId, MilestoneRequest request) {
        log.info("Ajout d'un jalon '{}' au todo #{}", request.getTitle(), todoId);
        Todo todo = todoService.getTodoForCurrentUser(todoId);

        Milestone milestone = Milestone.builder()
                .title(request.getTitle())
                .completed(request.isCompleted())
                .todo(todo)
                .build();

        Milestone saved = milestoneRepository.save(milestone);
        log.info("Jalon #{} créé avec succès pour le todo #{}", saved.getId(), todoId);
        return milestoneMapper.mapMilestoneToResponse(saved);
    }

    @Transactional
    public MilestoneResponse updateMilestone(Long milestoneId, MilestoneRequest request) {
        log.info("Mise à jour du jalon #{}", milestoneId);
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> {
                    log.warn("Jalon #{} introuvable", milestoneId);
                    return new EntityNotFoundException("Jalon non trouvé");
                });

        // Verify ownership
        todoService.getTodoForCurrentUser(milestone.getTodo().getId());

        milestone.setTitle(request.getTitle());
        milestone.setCompleted(request.isCompleted());

        return milestoneMapper.mapMilestoneToResponse(milestoneRepository.save(milestone));
    }

    @Transactional
    public void deleteMilestone(Long milestoneId) {
        log.info("Suppression du jalon #{}", milestoneId);
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> {
                    log.warn("Jalon #{} introuvable pour suppression", milestoneId);
                    return new EntityNotFoundException("Jalon non trouvé");
                });

        // Verify ownership
        todoService.getTodoForCurrentUser(milestone.getTodo().getId());

        milestoneRepository.delete(milestone);
    }

    @Transactional(readOnly = true)
    public List<MilestoneResponse> getMilestonesByTodoId(Long todoId) {
        log.debug("Récupération des jalons pour le todo #{}", todoId);
        todoService.getTodoForCurrentUser(todoId);
        return milestoneRepository.findByTodoIdOrderByCreatedAtAsc(todoId)
                .stream()
                .map(milestoneMapper::mapMilestoneToResponse)
                .toList();
    }
}
