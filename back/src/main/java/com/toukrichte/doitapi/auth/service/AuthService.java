package com.toukrichte.doitapi.auth.service;

import com.toukrichte.doitapi.dto.AuthResponse;
import com.toukrichte.doitapi.dto.LoginRequest;
import com.toukrichte.doitapi.dto.RegisterRequest;
import com.toukrichte.doitapi.entity.User;
import com.toukrichte.doitapi.repository.UserRepository;
import com.toukrichte.doitapi.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;


    public record AuthResult(String token, AuthResponse response) {}

    private AuthResponse buildResponse(User user) {
        return AuthResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .pomodoroDuration(user.getPomodoroDuration())
                .shortBreakDuration(user.getShortBreakDuration())
                .longBreakDuration(user.getLongBreakDuration())
                .build();
    }

    @Transactional
    public AuthResult register(RegisterRequest request) {
        log.info("Tentative d'inscription pour l'utilisateur : {}", request.getUsername());
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Échec d'inscription — nom d'utilisateur déjà pris : {}", request.getUsername());
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà pris");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Échec d'inscription — email déjà utilisé : {}", request.getEmail());
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(user);
        log.info("Utilisateur inscrit avec succès : {}", user.getUsername());

        String token = jwtTokenProvider.generateToken(user.getUsername());
        return new AuthResult(token, buildResponse(user));
    }

    @Transactional(readOnly = true)
    public AuthResult login(LoginRequest request) {
        log.info("Tentative de connexion pour : {}", request.getUsername());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        log.info("Connexion réussie pour : {}", user.getUsername());
        String token = jwtTokenProvider.generateToken(user.getUsername());
        return new AuthResult(token, buildResponse(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse getCurrentUser(String username) {
        log.debug("Récupération du profil courant pour : {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));
        return buildResponse(user);
    }
}
