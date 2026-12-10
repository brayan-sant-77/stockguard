package br.com.stockguard.dto.response;

import br.com.stockguard.domain.enums.StockStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Dados completos de um produto retornados pela API")
public record ProductResponse(
        @Schema(description = "ID do produto", example = "1")
        Long id,

        @Schema(description = "Nome do produto", example = "Arroz Tipo 1 5kg")
        String name,

        @Schema(description = "Descrição do produto", example = "Pacote de arroz branco tipo 1 de 5kg")
        String description,

        @Schema(description = "Código SKU do produto", example = "ARZ-5KG-001")
        String code,

        @Schema(description = "Preço unitário", example = "25.90")
        BigDecimal price,

        @Schema(description = "Quantidade atual em estoque", example = "100")
        int stockQuantity,

        @Schema(description = "Estoque mínimo configurado", example = "20")
        int minimumStock,

        @Schema(description = "Situação atual do estoque", example = "NORMAL")
        StockStatus stockStatus,

        @Schema(description = "Indica se o produto está ativo", example = "true")
        boolean active,

        @Schema(description = "Data de inativação lógica, quando aplicável")
        LocalDateTime deletedAt,

        @Schema(description = "Categoria do produto")
        CategoryResponse category,

        @Schema(description = "Fornecedores associados ao produto")
        List<SupplierResponse> suppliers
) {
}
