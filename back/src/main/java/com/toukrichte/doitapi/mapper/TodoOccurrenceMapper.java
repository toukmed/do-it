package com.toukrichte.doitapi.mapper;

import com.toukrichte.doitapi.dto.TodoOccurrenceResponse;
import com.toukrichte.doitapi.entity.TodoOccurrence;
import org.springframework.stereotype.Component;

@Component
public class TodoOccurrenceMapper {
    
    public TodoOccurrenceResponse mapOccurrenceToResponse(TodoOccurrence occurrence) {
        if (occurrence == null) return null;
        return TodoOccurrenceResponse.builder()
                .id(occurrence.getId())
                .occurrenceDate(occurrence.getOccurrenceDate())
                .isCompleted(occurrence.getIsCompleted())
                .finalStatus(occurrence.getFinalStatus())
                .currentStatus(occurrence.getCurrentStatus())
                .build();
    }
}

