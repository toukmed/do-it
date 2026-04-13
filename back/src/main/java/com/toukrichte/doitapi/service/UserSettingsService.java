package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.dto.UserSettingsRequest;
import com.toukrichte.doitapi.dto.UserSettingsResponse;
import com.toukrichte.doitapi.entity.User;
import com.toukrichte.doitapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserSettingsService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public UserSettingsResponse getSettings() {
        User user = currentUserService.getCurrentUser();
        log.debug("Récupération des paramètres pour l'utilisateur #{}", user.getId());
        return new UserSettingsResponse(
                user.getPomodoroDuration(),
                user.getShortBreakDuration(),
                user.getLongBreakDuration()
        );
    }

    @Transactional
    public UserSettingsResponse updateSettings(UserSettingsRequest request) {
        User user = currentUserService.getCurrentUser();
        log.info("Mise à jour des paramètres Pomodoro pour l'utilisateur #{} : travail={}min, pause courte={}min, pause longue={}min",
                user.getId(), request.getPomodoroDuration(), request.getShortBreakDuration(), request.getLongBreakDuration());
        user.setPomodoroDuration(request.getPomodoroDuration());
        user.setShortBreakDuration(request.getShortBreakDuration());
        user.setLongBreakDuration(request.getLongBreakDuration());
        userRepository.save(user);
        return new UserSettingsResponse(
                user.getPomodoroDuration(),
                user.getShortBreakDuration(),
                user.getLongBreakDuration()
        );
    }
}
