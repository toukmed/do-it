package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.dto.MilestoneRequest;
import com.toukrichte.doitapi.dto.MilestoneResponse;
import com.toukrichte.doitapi.entity.Milestone;
import com.toukrichte.doitapi.entity.Todo;
import com.toukrichte.doitapi.entity.User;
import com.toukrichte.doitapi.repository.MilestoneRepository;
import com.toukrichte.doitapi.repository.TodoRepository;
import com.toukrichte.doitapi.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;


    public User getCurrentUser() {
        log.debug("Résolution de l'utilisateur courant depuis le SecurityContext");
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> {
                    log.error("Principal authentifié introuvable en base — incohérence token/DB pour : {}", userDetails.getUsername());
                    return new EntityNotFoundException("Utilisateur non trouvé");
                });
    }
}

