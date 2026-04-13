package com.toukrichte.doitapi.mapper;

import com.toukrichte.doitapi.dto.LearningSourceResponse;
import com.toukrichte.doitapi.dto.LearningTopicResponse;
import com.toukrichte.doitapi.entity.LearningTopic;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LearningTopicMapper {

    public LearningTopicResponse mapTopicToResponse(LearningTopic topic) {
        if (topic == null) return null;

        List<LearningSourceResponse> sourceResponses = topic.getSources() != null
                ? topic.getSources().stream()
                    .map(src -> LearningSourceResponse.builder()
                            .id(src.getId())
                            .sourceType(src.getSourceType())
                            .value(src.getValue())
                            .createdAt(src.getCreatedAt())
                            .build())
                    .toList()
                : List.of();

        return LearningTopicResponse.builder()
                .id(topic.getId())
                .name(topic.getName())
                .description(topic.getDescription())
                .dailyStudyGoalMinutes(topic.getDailyStudyGoalMinutes())
                .active(topic.isActive())
                .sources(sourceResponses)
                .createdAt(topic.getCreatedAt())
                .updatedAt(topic.getUpdatedAt())
                .build();
    }
}

