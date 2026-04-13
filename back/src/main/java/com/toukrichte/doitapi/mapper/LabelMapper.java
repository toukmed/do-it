package com.toukrichte.doitapi.mapper;

import com.toukrichte.doitapi.dto.LabelResponse;
import com.toukrichte.doitapi.entity.Label;
import org.springframework.stereotype.Component;

@Component
public class LabelMapper {
    
    public LabelResponse mapLabelToResponse(Label label) {
        if (label == null) return null;
        return LabelResponse.builder()
                .id(label.getId())
                .name(label.getName())
                .color(label.getColor())
                .createdAt(label.getCreatedAt())
                .updatedAt(label.getUpdatedAt())
                .build();
    }
}

