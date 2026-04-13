package com.toukrichte.doitapi.controller;

import com.toukrichte.doitapi.dto.PomodoroSessionRequest;
import com.toukrichte.doitapi.dto.PomodoroSessionResponse;
import com.toukrichte.doitapi.service.PomodoroSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PomodoroSessionController {

    private final PomodoroSessionService pomodoroSessionService;

    @PostMapping("/pomodoro/sessions")
    public ResponseEntity<PomodoroSessionResponse> createSession(@Valid @RequestBody PomodoroSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pomodoroSessionService.createSession(request));
    }

    @GetMapping("/pomodoro/sessions")
    public ResponseEntity<List<PomodoroSessionResponse>> getSessions() {
        return ResponseEntity.ok(pomodoroSessionService.getSessions());
    }
}

