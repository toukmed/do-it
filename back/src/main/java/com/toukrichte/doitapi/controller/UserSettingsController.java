package com.toukrichte.doitapi.controller;

import com.toukrichte.doitapi.dto.UserSettingsRequest;
import com.toukrichte.doitapi.dto.UserSettingsResponse;
import com.toukrichte.doitapi.service.UserSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserSettingsController {

    private final UserSettingsService userSettingsService;


    @GetMapping("/settings")
    public ResponseEntity<UserSettingsResponse> getSettings() {
        return ResponseEntity.ok(userSettingsService.getSettings());
    }

    @PutMapping("/settings")
    public ResponseEntity<UserSettingsResponse> updateSettings(@Valid @RequestBody UserSettingsRequest request) {
        return ResponseEntity.ok(userSettingsService.updateSettings(request));
    }
}

