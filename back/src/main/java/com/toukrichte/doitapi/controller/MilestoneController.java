package com.toukrichte.doitapi.controller;

import com.toukrichte.doitapi.dto.MilestoneRequest;
import com.toukrichte.doitapi.dto.MilestoneResponse;
import com.toukrichte.doitapi.service.MilestoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneService milestoneService;


    @GetMapping("/tasks/{taskId}/milestones")
    public ResponseEntity<List<MilestoneResponse>> getMilestones(@PathVariable Long taskId) {
        return ResponseEntity.ok(milestoneService.getMilestonesByTodoId(taskId));
    }

    @PostMapping("/tasks/{taskId}/milestones")
    public ResponseEntity<MilestoneResponse> addMilestone(@PathVariable Long taskId,
                                                           @Valid @RequestBody MilestoneRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(milestoneService.addMilestone(taskId, request));
    }

    @PutMapping("/milestones/{id}")
    public ResponseEntity<MilestoneResponse> updateMilestone(@PathVariable Long id,
                                                              @Valid @RequestBody MilestoneRequest request) {
        return ResponseEntity.ok(milestoneService.updateMilestone(id, request));
    }

    @DeleteMapping("/milestones/{id}")
    public ResponseEntity<Void> deleteMilestone(@PathVariable Long id) {
        milestoneService.deleteMilestone(id);
        return ResponseEntity.noContent().build();
    }
}

