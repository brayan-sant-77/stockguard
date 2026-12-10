package br.com.stockguard.dto.response;

import br.com.stockguard.domain.enums.TypeOfMovement;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Registro de movimentação de estoque")
public record StockMovementResponse(
        @Schema(description = "ID da movimentação", example = "1")
        Long id,

        @Schema(description = "ID do produto movimentado", example = "1")
        Long productId,

        @Schema(description = "Nome do produto", example = "Arroz Tipo 1 5kg")
        String productName,

        @Schema(description = "Código SKU do produto", example = "ARZ-5KG-001")
        String productCode,

        @Schema(description = "Tipo de movimentação (ENTRY ou EXIT)", example = "ENTRY")
        TypeOfMovement type,

        @Schema(description = "Quantidade movimentada", example = "50")
        int quantity,

        @Schema(description = "Data e hora da movimentação")
        LocalDateTime dateTime,

        @Schema(description = "Observação registrada", example = "Reposição de lote NF-1029")
        String observation,

        @Schema(description = "Indica se esta movimentação foi estornada", example = "false")
        boolean reversed,

        @Schema(description = "ID da movimentação original corrigida (em caso de estorno)")
        Long correctedMovementId
) {
}
