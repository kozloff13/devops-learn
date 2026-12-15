package com.practice.devopslearn.service;

import com.practice.devopslearn.dto.PrimarchCreateRequest;
import com.practice.devopslearn.dto.PrimarchResponse;
import com.practice.devopslearn.dto.PrimarchUpdateRequest;
import com.practice.devopslearn.entity.Primarch;
import com.practice.devopslearn.exception.PrimarchNotFoundException;
import com.practice.devopslearn.repository.PrimarchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrimarchService {

    private final PrimarchRepository primarchRepository;

    public List<PrimarchResponse> getAllSortedByName() {
        log.debug("Получение всех примархов в алфавитном порядке");
        List<Primarch> primarchs =
                primarchRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        log.debug("Найдено примархов: {}", primarchs.size());
        return primarchs.stream().map(PrimarchResponse::from).toList();
    }

    public List<PrimarchResponse> getByLoyalty(boolean isLoyal) {
        log.debug("Получение примархов по признаку лояльности: isLoyal={}", isLoyal);
        List<Primarch> primarchs = isLoyal
                ? primarchRepository.findByIsLoyalTrueOrderByNameAsc()
                : primarchRepository.findByIsLoyalFalseOrderByNameAsc();
        log.debug("Найдено примархов с isLoyal={}: {}", isLoyal, primarchs.size());
        return primarchs.stream().map(PrimarchResponse::from).toList();
    }

    public PrimarchResponse getById(UUID id) {
        log.debug("Получение примарха по id={}", id);
        return PrimarchResponse.from(findPrimarch(id));
    }

    @Transactional
    public PrimarchResponse create(PrimarchCreateRequest request) {
        log.info("Создание примарха: name={}, isLoyal={}", request.name(), request.isLoyal());
        Primarch primarch = Primarch.builder()
                .id(UUID.randomUUID())
                .name(request.name())
                .isLoyal(request.isLoyal())
                .build();
        Primarch saved = primarchRepository.save(primarch);
        log.info("Примарх создан с id={}", saved.getId());
        return PrimarchResponse.from(saved);
    }

    @Transactional
    public PrimarchResponse update(UUID id, PrimarchUpdateRequest request) {
        log.info("Редактирование примарха id={}: name={}, isLoyal={}",
                id, request.name(), request.isLoyal());
        Primarch primarch = findPrimarch(id);
        primarch.setName(request.name());
        primarch.setIsLoyal(request.isLoyal());
        Primarch updated = primarchRepository.save(primarch);
        log.info("Примарх с id={} обновлён", updated.getId());
        return PrimarchResponse.from(updated);
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Удаление примарха id={}", id);
        Primarch primarch = findPrimarch(id);
        primarchRepository.delete(primarch);
        log.info("Примарх с id={} удалён", id);
    }

    private Primarch findPrimarch(UUID id) {
        return primarchRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Примарх с id={} не найден", id);
                    return new PrimarchNotFoundException(id);
                });
    }
}
