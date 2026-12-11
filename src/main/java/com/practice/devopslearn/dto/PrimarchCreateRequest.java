package com.practice.devopslearn.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на создание примарха")
public record PrimarchCreateRequest(

        @NotBlank
        @Schema(description = "Имя примарха", example = "Roboute Guilliman",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @NotNull
        @Schema(description = "Признак лояльности Императору", example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED)
        Boolean isLoyal
) {
}
