 package com.toukrichte.doitapi.controller;

import com.toukrichte.doitapi.dto.*;
import com.toukrichte.doitapi.service.LearningTopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/learning/topics")
@RequiredArgsConstructor
public class LearningTopicController {

    private final LearningTopicService topicService;

    @GetMapping
    public ResponseEntity<List<LearningTopicResponse>> getAllTopics() {
        return ResponseEntity.ok(topicService.getAllTopics());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LearningTopicResponse> getTopicById(@PathVariable Long id) {
        return ResponseEntity.ok(topicService.getTopicById(id));
    }

    @PostMapping
    public ResponseEntity<LearningTopicResponse> createTopic(@Valid @RequestBody LearningTopicRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(topicService.createTopic(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LearningTopicResponse> updateTopic(@PathVariable Long id,
                                                              @Valid @RequestBody LearningTopicRequest request) {
        return ResponseEntity.ok(topicService.updateTopic(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopic(@PathVariable Long id) {
        topicService.deleteTopic(id);
        return ResponseEntity.noContent().build();
    }

    // ── Sources ─────────────────────────────────────────────────────────────────

    @GetMapping("/{topicId}/sources")
    public ResponseEntity<List<LearningSourceResponse>> getSources(@PathVariable Long topicId) {
        return ResponseEntity.ok(topicService.getSourcesForTopic(topicId));
    }

    @PostMapping("/{topicId}/sources")
    public ResponseEntity<LearningSourceResponse> addSource(@PathVariable Long topicId,
                                                             @Valid @RequestBody LearningSourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(topicService.addSource(topicId, request));
    }

    @DeleteMapping("/{topicId}/sources/{sourceId}")
    public ResponseEntity<Void> deleteSource(@PathVariable Long topicId, @PathVariable Long sourceId) {
        topicService.deleteSource(topicId, sourceId);
        return ResponseEntity.noContent().build();
    }
}

