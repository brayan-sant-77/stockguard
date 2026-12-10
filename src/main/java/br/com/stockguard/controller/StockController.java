package br.com.stockguard.controller;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.dto.request.StockEntryRequest;
import br.com.stockguard.dto.request.StockExitRequest;
import br.com.stockguard.dto.request.StockMovementCorrectionRequest;
import br.com.stockguard.dto.response.StockMovementResponse;
import br.com.stockguard.exception.ApiErrorResponse;
import br.com.stockguard.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/stock")
@Tag(name = "Movimentações de Estoque", description = "Endpoints para registro, consulta e estorno de movimentações de estoque")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/entries")
    @Operation(summary = "Registrar entrada de estoque", description = "Adiciona unidades ao estoque de um produto ativo e gera registro de auditoria.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Entrada registrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Produto inativo",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<StockMovementResponse> registerEntry(@Valid @RequestBody StockEntryRequest request) {
        StockMovementResponse created = stockService.registerEntry(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/exits")
    @Operation(summary = "Registrar saída de estoque", description = "Retira unidades do estoque de um produto ativo validando saldo disponível.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Saída registrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Estoque insuficiente ou produto inativo",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<StockMovementResponse> registerExit(@Valid @RequestBody StockExitRequest request) {
        StockMovementResponse created = stockService.registerExit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/movements/{id}/reverse")
    @Operation(summary = "Estornar movimentação", description = "Gera uma movimentação compensatória para corrigir uma movimentação anterior mantendo a trilha de auditoria.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimentação estornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Justificativa inválida",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Movimentação não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Movimentação já estornada, já é estorno, produto inativo ou saldo insuficiente",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<StockMovementResponse> reverseMovement(
            @PathVariable Long id,
            @Valid @RequestBody StockMovementCorrectionRequest request
    ) {
        StockMovementResponse reversal = stockService.reverseMovement(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(reversal);
    }

    @GetMapping("/movements")
    @Operation(summary = "Listar movimentações", description = "Lista o histórico de movimentações com filtros opcionais e paginação.")
    @ApiResponse(responseCode = "200", description = "Histórico de movimentações retornado com sucesso")
    public ResponseEntity<Page<StockMovementResponse>> getMovements(
            @Parameter(description = "Filtrar por ID do produto") @RequestParam(required = false) Long productId,
            @Parameter(description = "Filtrar por tipo de movimentação (ENTRY ou EXIT)") @RequestParam(required = false) TypeOfMovement type,
            @Parameter(description = "Data/hora inicial (ISO-8601)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Data/hora final (ISO-8601)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(stockService.findAll(productId, type, startDate, endDate, pageable));
    }

    @GetMapping("/movements/{id}")
    @Operation(summary = "Buscar movimentação por ID", description = "Retorna os detalhes de uma movimentação específica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimentação encontrada"),
            @ApiResponse(responseCode = "404", description = "Movimentação não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<StockMovementResponse> getMovementById(@PathVariable Long id) {
        return ResponseEntity.ok(stockService.findById(id));
    }

    @GetMapping("/products/{productId}/movements")
    @Operation(summary = "Listar movimentações de um produto", description = "Retorna o histórico paginado de movimentações de um produto específico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Histórico do produto retornado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Page<StockMovementResponse>> getMovementsByProduct(
            @PathVariable Long productId,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(stockService.findByProductId(productId, pageable));
    }
}
