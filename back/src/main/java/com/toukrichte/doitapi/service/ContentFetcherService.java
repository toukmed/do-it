package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.entity.LearningSource;
import com.toukrichte.doitapi.entity.SourceType;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ContentFetcherService {

    private static final int MAX_CONTENT_LENGTH = 8000; // chars per source
    private static final int JSOUP_TIMEOUT_MS = 10_000;

    @Value("${google.search.api-key:}")
    private String googleApiKey;

    @Value("${google.search.cx:}")
    private String googleSearchCx;

    private final RestClient restClient = RestClient.create();

    /**
     * Fetches raw text content for a list of sources.
     * Returns the aggregated text.
     */
    public String fetchContentForSources(List<LearningSource> sources) {
        StringBuilder aggregated = new StringBuilder();

        for (LearningSource source : sources) {
            try {
                String content;
                if (source.getSourceType() == SourceType.URL) {
                    content = fetchUrl(source.getValue());
                } else {
                    content = fetchSearchResults(source.getValue());
                }
                if (content != null && !content.isBlank()) {
                    aggregated.append("\n--- Source: ").append(source.getValue()).append(" ---\n");
                    aggregated.append(truncate(content, MAX_CONTENT_LENGTH));
                    aggregated.append("\n");
                }
            } catch (Exception e) {
                log.warn("Erreur lors de la récupération de la source '{}': {}", source.getValue(), e.getMessage());
            }
        }

        return aggregated.toString();
    }

    private String fetchUrl(String url) {
        try {
            log.debug("Fetching URL: {}", url);
            Document doc = Jsoup.connect(url)
                    .timeout(JSOUP_TIMEOUT_MS)
                    .userAgent("Mozilla/5.0 (compatible; DoItBot/1.0)")
                    .get();
            // Remove scripts and styles, get text
            doc.select("script, style, nav, footer, header, aside").remove();
            String text = doc.body() != null ? doc.body().text() : "";
            log.debug("Fetched {} chars from {}", text.length(), url);
            return text;
        } catch (Exception e) {
            log.warn("Impossible de récupérer l'URL {}: {}", url, e.getMessage());
            return "";
        }
    }

    @SuppressWarnings("unchecked")
    private String fetchSearchResults(String query) {
        if (googleApiKey.isBlank() || googleSearchCx.isBlank()) {
            log.warn("Google Search API non configurée — recherche '{}' ignorée", query);
            return "Recherche non disponible : veuillez configurer les clés API Google Search. Requête : " + query;
        }

        try {
            log.debug("Searching Google for: {}", query);
            String url = String.format(
                    "https://www.googleapis.com/customsearch/v1?key=%s&cx=%s&q=%s&num=3",
                    googleApiKey, googleSearchCx, java.net.URLEncoder.encode(query, "UTF-8")
            );

            Map<String, Object> response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(Map.class);

            if (response == null || !response.containsKey("items")) {
                return "";
            }

            List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");
            StringBuilder sb = new StringBuilder();
            for (Map<String, Object> item : items) {
                String link = (String) item.getOrDefault("link", "");
                String snippet = (String) item.getOrDefault("snippet", "");
                sb.append(snippet).append("\n");
                // Try to fetch full content from top results
                try {
                    String fullText = fetchUrl(link);
                    if (!fullText.isBlank()) {
                        sb.append(truncate(fullText, 3000)).append("\n");
                    }
                } catch (Exception e) {
                    log.debug("Impossible de récupérer le résultat de recherche {}: {}", link, e.getMessage());
                }
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("Erreur lors de la recherche Google pour '{}': {}", query, e.getMessage());
            return "";
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }
}

