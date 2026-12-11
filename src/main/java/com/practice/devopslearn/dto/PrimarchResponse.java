package com.practice.devopslearn.dto;

import com.practice.devopslearn.entity.Primarch;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Данные примарха")
public record PrimarchResponse(

        @Schema(description = "Уникальный идентификатор примарха",
                example = "0b5c7a2e-1f4d-4c8a-9e6b-3d1a2f5c7e90")
        UUID id,

        @Schema(description = "Имя примарха", example = "Roboute Guilliman")
        String name,

        @Schema(description = "Признак лояльности Императору", example = "true")
        Boolean isLoyal
) {

    public static PrimarchResponse from(Primarch primarch) {
        return new PrimarchResponse(primarch.getId(), primarch.getName(), primarch.getIsLoyal());
    }
}
