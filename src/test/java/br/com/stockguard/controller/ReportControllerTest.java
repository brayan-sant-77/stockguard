package br.com.stockguard.controller;

import br.com.stockguard.domain.enums.StockStatus;
import br.com.stockguard.dto.response.CategoryProductCountResponse;
import br.com.stockguard.dto.response.MovementReportResponse;
import br.com.stockguard.dto.response.ProductMovementVolumeResponse;
import br.com.stockguard.dto.response.StockAlertResponse;
import br.com.stockguard.dto.response.StockSummaryResponse;
import br.com.stockguard.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;

    @Test
    void shouldReturnStockAlertsSummaryAndMovementReport() throws Exception {
        when(reportService.getStockAlerts(StockStatus.OUT_OF_STOCK))
                .thenReturn(List.of(new StockAlertResponse(
                        2L, "Feijão", "FEJ-1", "Alimentos", 0, 10, StockStatus.OUT_OF_STOCK)));

        when(reportService.getStockSummary())
                .thenReturn(new StockSummaryResponse(
                        5L, 1L, 1L, List.of(new CategoryProductCountResponse(1L, "Alimentos", 5L))));

        when(reportService.getMovementReport(any(), any(), eq(5)))
                .thenReturn(new MovementReportResponse(
                        LocalDateTime.now().minusDays(30),
                        LocalDateTime.now(),
                        100L,
                        40L,
                        2L,
                        1L,
                        List.of(new ProductMovementVolumeResponse(1L, "Arroz", "ARZ-1", 3L, 140L))
                ));

        mockMvc.perform(get("/reports/stock-alerts").param("status", "OUT_OF_STOCK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("OUT_OF_STOCK"));

        mockMvc.perform(get("/reports/stock-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(5));

        mockMvc.perform(get("/reports/movements").param("topLimit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntriesQuantity").value(100));
    }

    @Test
    void shouldReturnBadRequestWhenReportParamsAreInvalid() throws Exception {
        when(reportService.getMovementReport(any(), any(), eq(0)))
                .thenThrow(new IllegalArgumentException("O limite de produtos mais movimentados deve ser maior que zero."));

        mockMvc.perform(get("/reports/movements").param("topLimit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }
}
