package br.com.stockguard.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Dados para registro de saída de estoque")
public record StockExitRequest(
        @Schema(description = "ID do produto", example = "1")
        @NotNull(message = "O ID do produto é obrigatório")
        Long productId,

        @Schema(description = "Quantidade a retirar do estoque", example = "10")
        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantity,

        @Schema(description = "Observação sobre a saída", example = "Venda pedido #458")
        String observation
) {
}
