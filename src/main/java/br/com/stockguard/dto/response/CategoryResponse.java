package br.com.stockguard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de categoria retornados pela API")
public record CategoryResponse(
        @Schema(description = "ID da categoria", example = "1")
        Long id,

        @Schema(description = "Nome da categoria", example = "Alimentos")
        String name,

        @Schema(description = "Descrição da categoria", example = "Produtos alimentícios não perecíveis")
        String description
) {
}
