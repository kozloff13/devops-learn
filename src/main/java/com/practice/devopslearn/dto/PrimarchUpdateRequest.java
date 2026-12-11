package com.practice.devopslearn.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на редактирование примарха. Редактировать можно только поля name и isLoyal")
public record PrimarchUpdateRequest(

        @NotBlank
        @Schema(description = "Новое имя примарха", example = "Lion El'Jonson",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @NotNull
        @Schema(description = "Новый признак лояльности Императору", example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED)
        Boolean isLoyal
) {
}
