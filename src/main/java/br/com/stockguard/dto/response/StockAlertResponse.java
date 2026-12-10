package br.com.stockguard.dto.response;

import br.com.stockguard.domain.enums.StockStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Alerta de estoque mínimo ou zerado")
public record StockAlertResponse(
        @Schema(description = "ID do produto", example = "2")
        Long productId,

        @Schema(description = "Nome do produto", example = "Feijão Carioca 1kg")
        String productName,

        @Schema(description = "Código SKU do produto", example = "FEJ-1KG-001")
        String productCode,

        @Schema(description = "Nome da categoria", example = "Alimentos")
        String categoryName,

        @Schema(description = "Quantidade atual em estoque", example = "0")
        int stockQuantity,

        @Schema(description = "Estoque mínimo configurado", example = "10")
        int minimumStock,

        @Schema(description = "Situação do estoque (LOW_STOCK ou OUT_OF_STOCK)", example = "OUT_OF_STOCK")
        StockStatus status
) {
}
