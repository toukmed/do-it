package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.dto.*;
import com.toukrichte.doitapi.entity.LearningSource;
import com.toukrichte.doitapi.entity.LearningTopic;
import com.toukrichte.doitapi.entity.User;
import com.toukrichte.doitapi.mapper.LearningTopicMapper;
import com.toukrichte.doitapi.repository.LearningSourceRepository;
import com.toukrichte.doitapi.repository.LearningTopicRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningTopicService {

    private final LearningTopicRepository topicRepository;
    private final LearningSourceRepository sourceRepository;
    private final CurrentUserService currentUserService;
    private final LearningTopicMapper topicMapper;

    private LearningTopic getTopicForCurrentUser(Long topicId) {
        User user = currentUserService.getCurrentUser();
        return topicRepository.findByIdAndUserId(topicId, user.getId())
                .orElseThrow(() -> {
                    log.warn("Topic #{} introuvable pour l'utilisateur #{}", topicId, user.getId());
                    return new EntityNotFoundException("Sujet d'apprentissage non trouvé");
                });
    }

    // ── Topics CRUD ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<LearningTopicResponse> getAllTopics() {
        User user = currentUserService.getCurrentUser();
        log.debug("Récupération des topics pour l'utilisateur #{}", user.getId());
        return topicRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(topicMapper::mapTopicToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LearningTopicResponse getTopicById(Long id) {
        log.debug("Récupération du topic #{}", id);
        return topicMapper.mapTopicToResponse(getTopicForCurrentUser(id));
    }

    @Transactional
    public LearningTopicResponse createTopic(LearningTopicRequest request) {
        User user = currentUserService.getCurrentUser();
        log.info("Création du topic '{}' pour l'utilisateur #{}", request.getName(), user.getId());

        LearningTopic topic = new LearningTopic(
                request.getName(),
                request.getDescription(),
                request.getDailyStudyGoalMinutes(),
                user
        );
        if (request.getActive() != null) {
            topic.setActive(request.getActive());
        }

        LearningTopic saved = topicRepository.save(topic);
        log.info("Topic #{} créé avec succès", saved.getId());
        return topicMapper.mapTopicToResponse(saved);
    }

    @Transactional
    public LearningTopicResponse updateTopic(Long id, LearningTopicRequest request) {
        log.info("Mise à jour du topic #{}", id);
        LearningTopic topic = getTopicForCurrentUser(id);

        topic.setName(request.getName());
        topic.setDescription(request.getDescription());
        topic.setDailyStudyGoalMinutes(request.getDailyStudyGoalMinutes());
        if (request.getActive() != null) {
            topic.setActive(request.getActive());
        }

        topicRepository.save(topic);
        return topicMapper.mapTopicToResponse(getTopicForCurrentUser(id));
    }

    @Transactional
    public void deleteTopic(Long id) {
        log.info("Suppression du topic #{}", id);
        topicRepository.delete(getTopicForCurrentUser(id));
    }

    // ── Sources CRUD ────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<LearningSourceResponse> getSourcesForTopic(Long topicId) {
        LearningTopic topic = getTopicForCurrentUser(topicId);
        return topic.getSources().stream()
                .map(src -> LearningSourceResponse.builder()
                        .id(src.getId())
                        .sourceType(src.getSourceType())
                        .value(src.getValue())
                        .createdAt(src.getCreatedAt())
                        .build())
                .toList();
    }

    @Transactional
    public LearningSourceResponse addSource(Long topicId, LearningSourceRequest request) {
        LearningTopic topic = getTopicForCurrentUser(topicId);
        log.info("Ajout d'une source ({}) au topic #{}", request.getSourceType(), topicId);

        LearningSource source = new LearningSource(request.getSourceType(), request.getValue(), topic);
        LearningSource saved = sourceRepository.save(source);

        return LearningSourceResponse.builder()
                .id(saved.getId())
                .sourceType(saved.getSourceType())
                .value(saved.getValue())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Transactional
    public void deleteSource(Long topicId, Long sourceId) {
        LearningTopic topic = getTopicForCurrentUser(topicId);
        LearningSource source = sourceRepository.findById(sourceId)
                .orElseThrow(() -> new EntityNotFoundException("Source non trouvée"));

        if (!source.getTopic().getId().equals(topic.getId())) {
            throw new EntityNotFoundException("Source #" + sourceId + " n'appartient pas au topic #" + topicId);
        }

        log.info("Suppression de la source #{} du topic #{}", sourceId, topicId);
        sourceRepository.delete(source);
    }
}

