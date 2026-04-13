package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.dto.PomodoroSessionRequest;
import com.toukrichte.doitapi.dto.PomodoroSessionResponse;
import com.toukrichte.doitapi.entity.PomodoroSession;
import com.toukrichte.doitapi.entity.User;
import com.toukrichte.doitapi.repository.PomodoroSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PomodoroSessionService {

    private final PomodoroSessionRepository pomodoroSessionRepository;
    private final CurrentUserService currentUserService;

    private PomodoroSessionResponse mapToResponse(PomodoroSession session) {
        return new PomodoroSessionResponse(
                session.getId(),
                session.getType(),
                session.getDurationMinutes(),
                session.getStartedAt(),
                session.getCompletedAt()
        );
    }

    @Transactional
    public PomodoroSessionResponse createSession(PomodoroSessionRequest request) {
        User user = currentUserService.getCurrentUser();
        log.info("Sauvegarde d'une session Pomodoro : type={}, durée={}min, userId={}",
                request.getType(), request.getDurationMinutes(), user.getId());

        PomodoroSession session = new PomodoroSession();
        session.setType(request.getType());
        session.setDurationMinutes(request.getDurationMinutes());
        session.setStartedAt(LocalDateTime.now().minusMinutes(request.getDurationMinutes()));
        session.setCompletedAt(LocalDateTime.now());
        session.setUser(user);

        PomodoroSession saved = pomodoroSessionRepository.save(session);
        log.info("Session Pomodoro #{} enregistrée avec succès", saved.getId());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PomodoroSessionResponse> getSessions() {
        User user = currentUserService.getCurrentUser();
        log.debug("Récupération des sessions Pomodoro pour l'utilisateur #{}", user.getId());
        return pomodoroSessionRepository.findByUserIdOrderByStartedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
}


