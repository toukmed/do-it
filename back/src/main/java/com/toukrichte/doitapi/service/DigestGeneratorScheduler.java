package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.entity.LearningDigest;
import com.toukrichte.doitapi.entity.LearningTopic;
import com.toukrichte.doitapi.repository.LearningDigestRepository;
import com.toukrichte.doitapi.repository.LearningTopicRepository;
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
public class DigestGeneratorScheduler {

    private final LearningTopicRepository topicRepository;
    private final LearningDigestRepository digestRepository;
    private final ContentFetcherService contentFetcherService;
    private final OpenAiSummaryService openAiSummaryService;

    /**
     * Runs daily at 5:00 AM (Europe/Paris) to generate digests for all active topics.
     */
    @Scheduled(cron = "0 0 5 * * *", zone = "Europe/Paris")
    @Transactional
    public void generateDailyDigests() {
        LocalDate today = LocalDate.now();
        log.info("Démarrage de la génération quotidienne des digests pour le {}", today);

        List<LearningTopic> activeTopics = topicRepository.findByActiveTrue();
        int generated = 0;
        int skipped = 0;

        for (LearningTopic topic : activeTopics) {
            try {
                // Skip if digest already exists for today
                if (digestRepository.findByTopicIdAndDigestDate(topic.getId(), today).isPresent()) {
                    log.debug("Digest déjà existant pour le topic #{} le {}", topic.getId(), today);
                    skipped++;
                    continue;
                }

                // Skip if no sources configured
                if (topic.getSources() == null || topic.getSources().isEmpty()) {
                    log.debug("Aucune source configurée pour le topic #{}, ignoré", topic.getId());
                    skipped++;
                    continue;
                }

                // Fetch content from sources
                String rawContent = contentFetcherService.fetchContentForSources(topic.getSources());
                if (rawContent.isBlank()) {
                    log.warn("Aucun contenu récupéré pour le topic #{}", topic.getId());
                    skipped++;
                    continue;
                }

                // Generate digest via LLM
                String digestContent = openAiSummaryService.generateDigest(
                        topic.getName(),
                        rawContent,
                        topic.getDailyStudyGoalMinutes()
                );

                // Save digest
                LearningDigest digest = new LearningDigest(topic, today, digestContent, LocalDateTime.now());
                digestRepository.save(digest);
                generated++;

                log.info("Digest généré pour le topic #{} ('{}')", topic.getId(), topic.getName());
            } catch (Exception e) {
                log.error("Erreur lors de la génération du digest pour le topic #{}: {}", topic.getId(), e.getMessage(), e);
            }
        }

        log.info("Génération terminée : {} digests créés, {} ignorés sur {} topics actifs",
                generated, skipped, activeTopics.size());
    }

    /**
     * Manually trigger digest generation for a specific topic (on-demand).
     */
    @Transactional
    public LearningDigest generateDigestForTopic(Long topicId) {
        LearningTopic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic non trouvé: " + topicId));

        LocalDate today = LocalDate.now();

        // Return existing if already generated
        var existing = digestRepository.findByTopicIdAndDigestDate(topicId, today);
        if (existing.isPresent()) {
            return existing.get();
        }

        if (topic.getSources() == null || topic.getSources().isEmpty()) {
            throw new IllegalStateException("Aucune source configurée pour le topic #" + topicId);
        }

        String rawContent = contentFetcherService.fetchContentForSources(topic.getSources());
        String digestContent = openAiSummaryService.generateDigest(
                topic.getName(),
                rawContent,
                topic.getDailyStudyGoalMinutes()
        );

        LearningDigest digest = new LearningDigest(topic, today, digestContent, LocalDateTime.now());
        return digestRepository.save(digest);
    }
}

