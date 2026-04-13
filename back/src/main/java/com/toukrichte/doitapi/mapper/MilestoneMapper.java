package com.toukrichte.doitapi.mapper;

import com.toukrichte.doitapi.dto.MilestoneResponse;
import com.toukrichte.doitapi.entity.Milestone;
import org.springframework.stereotype.Component;

@Component
public class MilestoneMapper {

    public MilestoneResponse mapMilestoneToResponse(Milestone milestone) {
        return MilestoneResponse.builder()
                .id(milestone.getId())
                .title(milestone.getTitle())
                .completed(milestone.isCompleted())
                .createdAt(milestone.getCreatedAt())
                .updatedAt(milestone.getUpdatedAt())
                .build();
    }
}
