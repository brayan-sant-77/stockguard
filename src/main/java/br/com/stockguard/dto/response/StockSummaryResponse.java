package br.com.stockguard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Resumo geral do estoque")
public record StockSummaryResponse(
        @Schema(description = "Total de produtos ativos cadastrados", example = "45")
        long totalProducts,

        @Schema(description = "Quantidade de produtos abaixo do estoque mínimo (com estoque > 0)", example = "4")
        long lowStockProductsCount,

        @Schema(description = "Quantidade de produtos sem estoque (estoque == 0)", example = "2")
        long outOfStockProductsCount,

        @Schema(description = "Distribuição de produtos ativos por categoria")
        List<CategoryProductCountResponse> productsByCategory
) {
}
