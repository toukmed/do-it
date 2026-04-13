package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.dto.LearningDigestResponse;
import com.toukrichte.doitapi.entity.LearningDigest;
import com.toukrichte.doitapi.entity.LearningTopic;
import com.toukrichte.doitapi.entity.User;
import com.toukrichte.doitapi.mapper.LearningDigestMapper;
import com.toukrichte.doitapi.repository.LearningDigestRepository;
import com.toukrichte.doitapi.repository.LearningTopicRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningDigestService {

    private final LearningDigestRepository digestRepository;
    private final LearningTopicRepository topicRepository;
    private final CurrentUserService currentUserService;
    private final LearningDigestMapper digestMapper;

    private LearningTopic getTopicForCurrentUser(Long topicId) {
        User user = currentUserService.getCurrentUser();
        return topicRepository.findByIdAndUserId(topicId, user.getId())
                .orElseThrow(() -> {
                    log.warn("Topic #{} introuvable pour l'utilisateur #{}", topicId, user.getId());
                    return new EntityNotFoundException("Sujet d'apprentissage non trouvé");
                });
    }

    @Transactional(readOnly = true)
    public List<LearningDigestResponse> getDigestsForTopic(Long topicId) {
        getTopicForCurrentUser(topicId); // ensure ownership
        log.debug("Récupération des digests pour le topic #{}", topicId);
        return digestRepository.findByTopicIdOrderByDigestDateDesc(topicId)
                .stream()
                .map(digestMapper::mapDigestToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LearningDigestResponse getDigestByDate(Long topicId, LocalDate date) {
        getTopicForCurrentUser(topicId); // ensure ownership
        LearningDigest digest = digestRepository.findByTopicIdAndDigestDate(topicId, date)
                .orElseThrow(() -> new EntityNotFoundException("Aucun digest trouvé pour cette date"));
        return digestMapper.mapDigestToResponse(digest);
    }

    @Transactional(readOnly = true)
    public List<LearningDigestResponse> getTodayDigests() {
        User user = currentUserService.getCurrentUser();
        LocalDate today = LocalDate.now();
        log.debug("Récupération des digests du jour pour l'utilisateur #{}", user.getId());
        return digestRepository.findByTopicUserIdAndDigestDate(user.getId(), today)
                .stream()
                .map(digestMapper::mapDigestToResponse)
                .toList();
    }

    @Transactional
    public LearningDigestResponse saveReflection(Long digestId, String reflection) {
        User user = currentUserService.getCurrentUser();
        LearningDigest digest = digestRepository.findById(digestId)
                .orElseThrow(() -> new EntityNotFoundException("Digest non trouvé"));

        // Verify ownership
        if (!digest.getTopic().getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Digest non trouvé");
        }

        log.info("Sauvegarde de la réflexion pour le digest #{}", digestId);
        digest.setReflection(reflection);
        digestRepository.save(digest);
        return digestMapper.mapDigestToResponse(digest);
    }
}

