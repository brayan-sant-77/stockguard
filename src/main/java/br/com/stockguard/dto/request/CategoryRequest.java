package br.com.stockguard.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro ou atualização de categoria")
public record CategoryRequest(
        @Schema(description = "Nome único da categoria", example = "Alimentos")
        @NotBlank(message = "O nome da categoria é obrigatório")
        @Size(max = 120, message = "O nome da categoria deve ter no máximo 120 caracteres")
        String name,

        @Schema(description = "Descrição opcional da categoria", example = "Produtos alimentícios não perecíveis")
        String description
) {
}
