package com.toukrichte.doitapi.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class OpenAiSummaryService {

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String model;

    @Value("${openai.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    private final RestClient restClient = RestClient.create();

    @PostConstruct
    void logConfig() {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("⚠️  LLM API key is NOT configured. Digests will use fallback mode. Set OPENAI_API_KEY in .env or environment.");
        } else {
            String maskedKey = apiKey.length() > 12
                    ? apiKey.substring(0, 4) + "..." + apiKey.substring(apiKey.length() - 4)
                    : "****";
            log.info("✅ LLM API configured — base-url: {} | model: {} | key: {}", baseUrl, model, maskedKey);
        }
    }

    /**
     * Generates a learning digest from raw content using OpenAI's API.
     *
     * @param topicName      the name of the learning topic
     * @param rawContent     the aggregated raw text from sources
     * @param studyMinutes   the target study duration in minutes
     * @return the generated summary/digest text
     */
    @SuppressWarnings("unchecked")
    public String generateDigest(String topicName, String rawContent, int studyMinutes) {
        if (apiKey.isBlank()) {
            log.warn("Clé API OpenAI non configurée — génération de digest impossible");
            return generateFallbackDigest(topicName, rawContent, studyMinutes);
        }

        try {
            String systemPrompt = String.format(
                    "Tu es un assistant pédagogique expert. Tu dois créer un digest d'apprentissage quotidien " +
                    "sur le sujet « %s ». Le digest doit être structuré, clair et lisible en environ %d minutes. " +
                    "Utilise le format Markdown avec des titres, des points clés, et un résumé. " +
                    "Termine par 2-3 questions de réflexion pour approfondir la compréhension.",
                    topicName, studyMinutes
            );

            String userPrompt = "Voici le contenu brut collecté à partir de mes sources. " +
                    "Crée un digest d'apprentissage structuré et engageant :\n\n" + rawContent;

            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "max_tokens", Math.min(4000, studyMinutes * 200),
                    "temperature", 0.7
            );

            Map<String, Object> response = restClient.post()
                    .uri(baseUrl + "/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    String content = (String) message.get("content");
                    log.info("Digest généré avec succès pour le topic '{}'", topicName);
                    return content;
                }
            }

            log.warn("Réponse OpenAI inattendue pour le topic '{}'", topicName);
            return generateFallbackDigest(topicName, rawContent, studyMinutes);
        } catch (Exception e) {
            log.error("Erreur lors de l'appel à l'API OpenAI pour '{}': {}", topicName, e.getMessage());
            return generateFallbackDigest(topicName, rawContent, studyMinutes);
        }
    }

    /**
     * Generates a basic fallback digest when OpenAI is unavailable.
     */
    private String generateFallbackDigest(String topicName, String rawContent, int studyMinutes) {
        String truncated = rawContent.length() > 2000 ? rawContent.substring(0, 2000) + "..." : rawContent;
        return String.format(
                "# 📚 Digest quotidien : %s\n\n" +
                "⏱ Temps de lecture estimé : %d minutes\n\n" +
                "---\n\n" +
                "## Contenu collecté\n\n" +
                "%s\n\n" +
                "---\n\n" +
                "## 💡 Questions de réflexion\n\n" +
                "1. Quels sont les points clés que vous avez retenus ?\n" +
                "2. Comment pouvez-vous appliquer ces connaissances ?\n" +
                "3. Quelles questions restent sans réponse ?\n\n" +
                "*Ce digest a été généré sans IA (clé API non configurée). " +
                "Configurez `OPENAI_API_KEY` pour des résumés intelligents.*",
                topicName, studyMinutes, truncated
        );
    }
}

