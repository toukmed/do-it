package com.toukrichte.doitapi.controller;

import com.toukrichte.doitapi.dto.LearningDigestResponse;
import com.toukrichte.doitapi.dto.ReflectionRequest;
import com.toukrichte.doitapi.entity.LearningDigest;
import com.toukrichte.doitapi.mapper.LearningDigestMapper;
import com.toukrichte.doitapi.service.DigestGeneratorScheduler;
import com.toukrichte.doitapi.service.LearningDigestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/learning")
@RequiredArgsConstructor
public class LearningDigestController {

    private final LearningDigestService digestService;
    private final DigestGeneratorScheduler digestGenerator;
    private final LearningDigestMapper digestMapper;

    @GetMapping("/digests/today")
    public ResponseEntity<List<LearningDigestResponse>> getTodayDigests() {
        return ResponseEntity.ok(digestService.getTodayDigests());
    }

    @GetMapping("/topics/{topicId}/digests")
    public ResponseEntity<List<LearningDigestResponse>> getDigestsForTopic(@PathVariable Long topicId) {
        return ResponseEntity.ok(digestService.getDigestsForTopic(topicId));
    }

    @GetMapping("/topics/{topicId}/digests/date")
    public ResponseEntity<LearningDigestResponse> getDigestByDate(
            @PathVariable Long topicId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(digestService.getDigestByDate(topicId, date));
    }

    @PatchMapping("/digests/{digestId}/reflection")
    public ResponseEntity<LearningDigestResponse> saveReflection(
            @PathVariable Long digestId,
            @Valid @RequestBody ReflectionRequest request) {
        return ResponseEntity.ok(digestService.saveReflection(digestId, request.getReflection()));
    }

    @PostMapping("/topics/{topicId}/digests/generate")
    public ResponseEntity<LearningDigestResponse> generateDigestNow(@PathVariable Long topicId) {
        LearningDigest digest = digestGenerator.generateDigestForTopic(topicId);
        return ResponseEntity.ok(digestMapper.mapDigestToResponse(digest));
    }
}

