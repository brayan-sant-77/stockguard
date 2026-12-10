package br.com.stockguard.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

@Schema(description = "Dados permitidos para atualização de produto (código e estoque não são alteráveis diretamente)")
public record ProductUpdateRequest(
        @Schema(description = "Nome do produto", example = "Arroz Tipo 1 5kg Premium")
        @NotBlank(message = "O nome do produto é obrigatório")
        @Size(max = 150, message = "O nome do produto deve ter no máximo 150 caracteres")
        String name,

        @Schema(description = "Descrição detalhada do produto", example = "Pacote de arroz branco tipo 1 selecionado")
        String description,

        @Schema(description = "Preço unitário do produto", example = "27.50")
        @NotNull(message = "O preço é obrigatório")
        @PositiveOrZero(message = "O preço não pode ser negativo")
        BigDecimal price,

        @Schema(description = "Quantidade mínima de alerta em estoque", example = "25")
        @NotNull(message = "O estoque mínimo é obrigatório")
        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
        Integer minimumStock,

        @Schema(description = "ID da categoria do produto", example = "1")
        @NotNull(message = "A categoria é obrigatória")
        Long categoryId,

        @Schema(description = "IDs dos fornecedores associados ao produto", example = "[1]")
        Set<Long> supplierIds
) {
}
