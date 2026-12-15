package com.practice.devopslearn.controller;

import com.practice.devopslearn.dto.PrimarchCreateRequest;
import com.practice.devopslearn.dto.PrimarchResponse;
import com.practice.devopslearn.dto.PrimarchUpdateRequest;
import com.practice.devopslearn.service.PrimarchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/primarchs")
@RequiredArgsConstructor
@Tag(name = "Primarchs", description = "Управление примархами Warhammer 40 000")
public class PrimarchController {

    private final PrimarchService primarchService;

    @GetMapping
    @Operation(summary = "Получить всех примархов",
            description = "Возвращает полный список примархов в алфавитном порядке по имени")
    @ApiResponse(responseCode = "200", description = "Список примархов",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PrimarchResponse.class))))
    public List<PrimarchResponse> getAll() {
        log.info("GET /api/v1/primarchs - запрос списка всех примархов");
        return primarchService.getAllSortedByName();
    }

    @GetMapping("/loyalty")
    @Operation(summary = "Получить примархов по признаку лояльности",
            description = "Возвращает примархов, отфильтрованных по признаку лояльности, в алфавитном порядке")
    @ApiResponse(responseCode = "200", description = "Список примархов",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PrimarchResponse.class))))
    public List<PrimarchResponse> getByLoyalty(
            @Parameter(description = "Признак лояльности Императору (true - лояльные, false - предатели)",
                    required = true, example = "true")
            @RequestParam boolean isLoyal) {
        log.info("GET /api/v1/primarchs/loyalty?isLoyal={} - запрос примархов по лояльности", isLoyal);
        return primarchService.getByLoyalty(isLoyal);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить примарха по id",
            description = "Возвращает одного примарха по его уникальному идентификатору")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Примарх найден",
                    content = @Content(schema = @Schema(implementation = PrimarchResponse.class))),
            @ApiResponse(responseCode = "404", description = "Примарх не найден", content = @Content)
    })
    public PrimarchResponse getById(
            @Parameter(description = "Уникальный идентификатор примарха",
                    example = "0b5c7a2e-1f4d-4c8a-9e6b-3d1a2f5c7e90")
            @PathVariable UUID id) {
        log.info("GET /api/v1/primarchs/{} - запрос примарха по id", id);
        return primarchService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить нового примарха",
            description = "Создаёт нового примарха. Идентификатор генерируется автоматически")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Примарх создан",
                    content = @Content(schema = @Schema(implementation = PrimarchResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос", content = @Content)
    })
    public PrimarchResponse create(@Valid @RequestBody PrimarchCreateRequest request) {
        log.info("POST /api/v1/primarchs - запрос на создание примарха: name={}", request.name());
        return primarchService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Отредактировать примарха",
            description = "Редактирует существующего примарха. Доступны для изменения только поля name и isLoyal")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Примарх обновлён",
                    content = @Content(schema = @Schema(implementation = PrimarchResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос", content = @Content),
            @ApiResponse(responseCode = "404", description = "Примарх не найден", content = @Content)
    })
    public PrimarchResponse update(
            @Parameter(description = "Уникальный идентификатор примарха",
                    example = "0b5c7a2e-1f4d-4c8a-9e6b-3d1a2f5c7e90")
            @PathVariable UUID id,
            @Valid @RequestBody PrimarchUpdateRequest request) {
        log.info("PUT /api/v1/primarchs/{} - запрос на редактирование примарха: name={}", id, request.name());
        return primarchService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить примарха",
            description = "Удаляет существующего примарха по его уникальному идентификатору")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Примарх удалён", content = @Content),
            @ApiResponse(responseCode = "404", description = "Примарх не найден", content = @Content)
    })
    public void delete(
            @Parameter(description = "Уникальный идентификатор примарха",
                    example = "0b5c7a2e-1f4d-4c8a-9e6b-3d1a2f5c7e90")
            @PathVariable UUID id) {
        log.info("DELETE /api/v1/primarchs/{} - запрос на удаление примарха", id);
        primarchService.delete(id);
    }
}
