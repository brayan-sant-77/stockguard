package br.com.stockguard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de fornecedor retornados pela API")
public record SupplierResponse(
        @Schema(description = "ID do fornecedor", example = "1")
        Long id,

        @Schema(description = "Razão social do fornecedor", example = "Distribuidora Alimentos Brasil Ltda")
        String companyName,

        @Schema(description = "CNPJ do fornecedor (somente dígitos)", example = "11222333000181")
        String cnpj,

        @Schema(description = "E-mail do fornecedor", example = "contato@distribuidorabrasil.com.br")
        String email,

        @Schema(description = "Telefone de contato", example = "(11) 99999-0000")
        String phone
) {
}
