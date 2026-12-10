package br.com.stockguard.dto.request;

import br.com.stockguard.validation.ValidCnpj;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro ou atualização de fornecedor")
public record SupplierRequest(
        @Schema(description = "Razão social do fornecedor", example = "Distribuidora Alimentos Brasil Ltda")
        @NotBlank(message = "A razão social é obrigatória")
        @Size(max = 150, message = "A razão social deve ter no máximo 150 caracteres")
        String companyName,

        @Schema(description = "CNPJ válido (com ou sem pontuação)", example = "11.222.333/0001-81")
        @NotBlank(message = "O CNPJ é obrigatório")
        @ValidCnpj
        String cnpj,

        @Schema(description = "E-mail de contato do fornecedor", example = "contato@distribuidorabrasil.com.br")
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Formato de e-mail inválido")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String email,

        @Schema(description = "Telefone de contato opcional", example = "(11) 99999-0000")
        @Size(max = 30, message = "O telefone deve ter no máximo 30 caracteres")
        String phone
) {
}
