package br.com.stockguard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Quantidade de produtos agrupada por categoria")
public record CategoryProductCountResponse(
        @Schema(description = "ID da categoria", example = "1")
        Long categoryId,

        @Schema(description = "Nome da categoria", example = "Alimentos")
        String categoryName,

        @Schema(description = "Quantidade de produtos ativos na categoria", example = "12")
        long productCount
) {
}
