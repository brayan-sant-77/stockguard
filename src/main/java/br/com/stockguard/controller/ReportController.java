package br.com.stockguard.controller;

import br.com.stockguard.domain.enums.StockStatus;
import br.com.stockguard.dto.response.MovementReportResponse;
import br.com.stockguard.dto.response.StockAlertResponse;
import br.com.stockguard.dto.response.StockSummaryResponse;
import br.com.stockguard.exception.ApiErrorResponse;
import br.com.stockguard.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/reports")
@Tag(name = "Relatórios", description = "Endpoints para alertas de estoque, resumo gerencial e relatórios de movimentação")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/stock-alerts")
    @Operation(summary = "Alertas de estoque", description = "Lista produtos ativos com estoque zerado ou abaixo do mínimo configurado.")
    @ApiResponse(responseCode = "200", description = "Lista de alertas retornada com sucesso")
    public ResponseEntity<List<StockAlertResponse>> getStockAlerts(
            @Parameter(description = "Filtrar por situação (LOW_STOCK ou OUT_OF_STOCK)") @RequestParam(required = false) StockStatus status
    ) {
        return ResponseEntity.ok(reportService.getStockAlerts(status));
    }

    @GetMapping("/stock-summary")
    @Operation(summary = "Resumo geral do estoque", description = "Retorna totais de produtos ativos, em alerta, sem estoque e distribuição por categoria.")
    @ApiResponse(responseCode = "200", description = "Resumo do estoque retornado com sucesso")
    public ResponseEntity<StockSummaryResponse> getStockSummary() {
        return ResponseEntity.ok(reportService.getStockSummary());
    }

    @GetMapping("/movements")
    @Operation(summary = "Relatório de movimentações por período", description = "Consolida totais de entradas, saídas e ranking dos produtos mais movimentados no período.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Parâmetros de período ou limite inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<MovementReportResponse> getMovementReport(
            @Parameter(description = "Início do período (ISO-8601). Padrão: 30 dias antes de endDate")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Fim do período (ISO-8601). Padrão: data/hora atual")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @Parameter(description = "Quantidade máxima de produtos no ranking")
            @RequestParam(defaultValue = "10") int topLimit
    ) {
        return ResponseEntity.ok(reportService.getMovementReport(startDate, endDate, topLimit));
    }
}
