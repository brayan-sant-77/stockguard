package br.com.stockguard.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

@Schema(description = "Dados para cadastro de um novo produto")
public record ProductRequest(
        @Schema(description = "Nome do produto", example = "Arroz Tipo 1 5kg")
        @NotBlank(message = "O nome do produto é obrigatório")
        @Size(max = 150, message = "O nome do produto deve ter no máximo 150 caracteres")
        String name,

        @Schema(description = "Descrição detalhada do produto", example = "Pacote de arroz branco tipo 1 de 5kg")
        String description,

        @Schema(description = "Código SKU único do produto", example = "ARZ-5KG-001")
        @NotBlank(message = "O código do produto é obrigatório")
        @Size(max = 60, message = "O código do produto deve ter no máximo 60 caracteres")
        String code,

        @Schema(description = "Preço unitário do produto (maior ou igual a zero)", example = "25.90")
        @NotNull(message = "O preço é obrigatório")
        @PositiveOrZero(message = "O preço não pode ser negativo")
        BigDecimal price,

        @Schema(description = "Quantidade inicial em estoque", example = "100")
        @NotNull(message = "A quantidade em estoque é obrigatória")
        @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa")
        Integer stockQuantity,

        @Schema(description = "Quantidade mínima de alerta em estoque", example = "20")
        @NotNull(message = "O estoque mínimo é obrigatório")
        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
        Integer minimumStock,

        @Schema(description = "ID da categoria à qual o produto pertence", example = "1")
        @NotNull(message = "A categoria é obrigatória")
        Long categoryId,

        @Schema(description = "IDs dos fornecedores associados ao produto", example = "[1, 2]")
        Set<Long> supplierIds
) {
}
