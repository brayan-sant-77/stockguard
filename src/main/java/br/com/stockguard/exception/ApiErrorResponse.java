package br.com.stockguard.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Estrutura padronizada de erro retornada pela API")
public record ApiErrorResponse(
        @Schema(description = "Data e hora do erro")
        LocalDateTime timestamp,

        @Schema(description = "Código HTTP", example = "400")
        int status,

        @Schema(description = "Código semântico do erro", example = "VALIDATION_ERROR")
        String errorCode,

        @Schema(description = "Mensagem descritiva do erro", example = "Dados de entrada inválidos")
        String message,

        @Schema(description = "Caminho da requisição", example = "/products")
        String path,

        @Schema(description = "Detalhes de campos inválidos (quando aplicável)")
        List<FieldErrorDetail> fieldErrors
) {
    public ApiErrorResponse(LocalDateTime timestamp, int status, String errorCode, String message, String path) {
        this(timestamp, status, errorCode, message, path, List.of());
    }

    @Schema(description = "Detalhe de erro de validação por campo")
    public record FieldErrorDetail(
            @Schema(description = "Nome do campo", example = "price")
            String field,
            @Schema(description = "Mensagem de validação", example = "O preço não pode ser negativo")
            String message
    ) {
    }
}
