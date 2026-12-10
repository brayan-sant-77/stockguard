package br.com.stockguard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Volume de movimentações de um produto")
public record ProductMovementVolumeResponse(
        @Schema(description = "ID do produto", example = "1")
        Long productId,

        @Schema(description = "Nome do produto", example = "Arroz Tipo 1 5kg")
        String productName,

        @Schema(description = "Código SKU do produto", example = "ARZ-5KG-001")
        String productCode,

        @Schema(description = "Total de operações registradas", example = "8")
        long totalMovements,

        @Schema(description = "Quantidade total movimentada (entradas + saídas)", example = "240")
        long totalMovedQuantity
) {
}
