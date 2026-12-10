package br.com.stockguard.controller;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.dto.request.StockEntryRequest;
import br.com.stockguard.dto.request.StockExitRequest;
import br.com.stockguard.dto.request.StockMovementCorrectionRequest;
import br.com.stockguard.dto.response.StockMovementResponse;
import br.com.stockguard.exception.InsufficientStockException;
import br.com.stockguard.exception.StockMovementNotFoundException;
import br.com.stockguard.service.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StockController.class)
class StockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StockService stockService;

    private StockMovementResponse movement(Long id, TypeOfMovement type, int qty, Long correctedId) {
        return new StockMovementResponse(
                id, 1L, "Arroz 5kg", "ARZ-001", type, qty, LocalDateTime.now(), "Obs", false, correctedId);
    }

    @Test
    void shouldRegisterEntryExitReverseAndQueryMovements() throws Exception {
        StockMovementResponse entry = movement(10L, TypeOfMovement.ENTRY, 50, null);
        StockMovementResponse exit = movement(11L, TypeOfMovement.EXIT, 10, null);
        StockMovementResponse reversal = movement(12L, TypeOfMovement.ENTRY, 10, 11L);

        when(stockService.registerEntry(any(StockEntryRequest.class))).thenReturn(entry);
        when(stockService.registerExit(any(StockExitRequest.class))).thenReturn(exit);
        when(stockService.reverseMovement(eq(11L), any(StockMovementCorrectionRequest.class))).thenReturn(reversal);
        when(stockService.findAll(any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entry), PageRequest.of(0, 20), 1));
        when(stockService.findById(10L)).thenReturn(entry);
        when(stockService.findByProductId(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entry), PageRequest.of(0, 20), 1));

        mockMvc.perform(post("/stock/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StockEntryRequest(1L, 50, "Compra"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("ENTRY"));

        mockMvc.perform(post("/stock/exits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StockExitRequest(1L, 10, "Venda"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("EXIT"));

        mockMvc.perform(post("/stock/movements/11/reverse")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StockMovementCorrectionRequest("Erro"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correctedMovementId").value(11));

        mockMvc.perform(get("/stock/movements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10));

        mockMvc.perform(get("/stock/movements/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));

        mockMvc.perform(get("/stock/products/1/movements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].productId").value(1));
    }

    @Test
    void shouldHandleInsufficientStockValidationAndNotFound() throws Exception {
        mockMvc.perform(post("/stock/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StockEntryRequest(1L, 0, "Inválido"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));

        when(stockService.registerExit(any(StockExitRequest.class)))
                .thenThrow(new InsufficientStockException(5, 20));
        mockMvc.perform(post("/stock/exits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StockExitRequest(1L, 20, "Venda"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("INSUFFICIENT_STOCK"));

        when(stockService.findById(999L)).thenThrow(new StockMovementNotFoundException(999L));
        mockMvc.perform(get("/stock/movements/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
    }
}
