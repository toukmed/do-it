package com.toukrichte.doitapi.mapper;

import com.toukrichte.doitapi.dto.LearningDigestResponse;
import com.toukrichte.doitapi.entity.LearningDigest;
import org.springframework.stereotype.Component;

@Component
public class LearningDigestMapper {

    public LearningDigestResponse mapDigestToResponse(LearningDigest digest) {
        if (digest == null) return null;
        return LearningDigestResponse.builder()
                .id(digest.getId())
                .topicId(digest.getTopic().getId())
                .topicName(digest.getTopic().getName())
                .digestDate(digest.getDigestDate())
                .content(digest.getContent())
                .reflection(digest.getReflection())
                .generatedAt(digest.getGeneratedAt())
                .createdAt(digest.getCreatedAt())
                .updatedAt(digest.getUpdatedAt())
                .build();
    }
}

