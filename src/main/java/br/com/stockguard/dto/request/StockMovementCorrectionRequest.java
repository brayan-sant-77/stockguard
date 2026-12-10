package br.com.stockguard.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Justificativa obrigatória para estorno/correção de movimentação de estoque")
public record StockMovementCorrectionRequest(
        @Schema(description = "Motivo do estorno para trilha de auditoria", example = "Lançamento em duplicidade na NF-1029")
        @NotBlank(message = "O motivo da correção é obrigatório")
        String reason
) {
}
