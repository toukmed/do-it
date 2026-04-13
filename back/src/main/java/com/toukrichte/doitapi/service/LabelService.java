package com.toukrichte.doitapi.service;

import com.toukrichte.doitapi.dto.LabelRequest;
import com.toukrichte.doitapi.dto.LabelResponse;
import com.toukrichte.doitapi.entity.Label;
import com.toukrichte.doitapi.entity.User;
import com.toukrichte.doitapi.mapper.LabelMapper;
import com.toukrichte.doitapi.repository.LabelRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LabelService {

    private final LabelRepository labelRepository;
    private final CurrentUserService currentUserService;
    private final LabelMapper labelMapper;

    @Transactional(readOnly = true)
    public List<LabelResponse> getAllLabelsForUser() {
        User user = currentUserService.getCurrentUser();
        log.debug("Fetching all labels for user #{}", user.getId());
        return labelRepository.findByUserId(user.getId())
                .stream()
                .map(labelMapper::mapLabelToResponse)
                .toList();
    }

    @Transactional
    public LabelResponse createLabel(LabelRequest request) {
        User user = currentUserService.getCurrentUser();
        log.info("Creating label '{}' for user #{}", request.getName(), user.getId());

        Label label = new Label(request.getName(), request.getColor(), user);
        Label saved = labelRepository.save(label);

        return labelMapper.mapLabelToResponse(saved);
    }

    @Transactional
    public LabelResponse updateLabel(Long id, LabelRequest request) {
        User user = currentUserService.getCurrentUser();
        Label label = labelRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Label #{} not found", id);
                    return new EntityNotFoundException("Label not found");
                });

        if (!label.getUser().getId().equals(user.getId())) {
            log.warn("User #{} attempted to update label #{} owned by user #{}", user.getId(), id, label.getUser().getId());
            throw new EntityNotFoundException("Label not found");
        }

        label.setName(request.getName());
        label.setColor(request.getColor());
        label.setUpdatedAt(LocalDateTime.now());

        return labelMapper.mapLabelToResponse(labelRepository.save(label));
    }

    @Transactional
    public void deleteLabel(Long id) {
        User user = currentUserService.getCurrentUser();
        Label label = labelRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Label #{} not found", id);
                    return new EntityNotFoundException("Label not found");
                });

        if (!label.getUser().getId().equals(user.getId())) {
            log.warn("User #{} attempted to delete label #{} owned by user #{}", user.getId(), id, label.getUser().getId());
            throw new EntityNotFoundException("Label not found");
        }

        log.info("Deleting label #{}", id);
        labelRepository.delete(label);
    }
}

