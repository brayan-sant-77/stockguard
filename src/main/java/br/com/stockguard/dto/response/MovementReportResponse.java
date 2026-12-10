package br.com.stockguard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Relatório consolidado de entradas, saídas e produtos mais movimentados em um período")
public record MovementReportResponse(
        @Schema(description = "Início do período analisado")
        LocalDateTime startDate,

        @Schema(description = "Fim do período analisado")
        LocalDateTime endDate,

        @Schema(description = "Quantidade total de unidades de entrada no período", example = "500")
        long totalEntriesQuantity,

        @Schema(description = "Quantidade total de unidades de saída no período", example = "320")
        long totalExitsQuantity,

        @Schema(description = "Número de registros de entrada no período", example = "10")
        long entriesCount,

        @Schema(description = "Número de registros de saída no período", example = "18")
        long exitsCount,

        @Schema(description = "Produtos com maior volume de movimentação no período")
        List<ProductMovementVolumeResponse> topMovedProducts
) {
}
