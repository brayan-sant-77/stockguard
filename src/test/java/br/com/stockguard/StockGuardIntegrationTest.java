package br.com.stockguard;

import br.com.stockguard.dto.request.CategoryRequest;
import br.com.stockguard.dto.request.ProductRequest;
import br.com.stockguard.dto.request.StockEntryRequest;
import br.com.stockguard.dto.request.StockExitRequest;
import br.com.stockguard.dto.request.StockMovementCorrectionRequest;
import br.com.stockguard.dto.request.SupplierRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class StockGuardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldExecuteCompleteStockLifecycleWithFlywayAndJpaValidation() throws Exception {
        MvcResult categoryRes = mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest("Grãos", "Cereais"))))
                .andExpect(status().isCreated())
                .andReturn();
        long categoryId = objectMapper.readTree(categoryRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult supplierRes = mockMvc.perform(post("/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SupplierRequest(
                                "Fornecedor Sul", "11.222.333/0001-81", "sul@fornecedor.com", "11999990000"))))
                .andExpect(status().isCreated())
                .andReturn();
        long supplierId = objectMapper.readTree(supplierRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult productRes = mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductRequest(
                                "Arroz 5kg", "Tipo 1", "ARZ-IT-01", new BigDecimal("24.50"),
                                10, 15, categoryId, Set.of(supplierId)))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stockStatus").value("LOW_STOCK"))
                .andReturn();
        long productId = objectMapper.readTree(productRes.getResponse().getContentAsString()).get("id").asLong();

        // Entry +20 -> stock 30 (NORMAL)
        mockMvc.perform(post("/stock/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StockEntryRequest(productId, 20, "Lote 1"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("ENTRY"));

        // Exit -25 -> stock 5 (LOW_STOCK)
        MvcResult exitRes = mockMvc.perform(post("/stock/exits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StockExitRequest(productId, 25, "Pedido 1"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("EXIT"))
                .andReturn();
        JsonNode exitNode = objectMapper.readTree(exitRes.getResponse().getContentAsString());
        long exitId = exitNode.get("id").asLong();

        // Alert and summary reports
        mockMvc.perform(get("/reports/stock-alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productCode").value("ARZ-IT-01"))
                .andExpect(jsonPath("$[0].status").value("LOW_STOCK"));

        mockMvc.perform(get("/reports/stock-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(1))
                .andExpect(jsonPath("$.lowStockProductsCount").value(1));

        // Reverse exit -> stock returns to 30
        mockMvc.perform(post("/stock/movements/" + exitId + "/reverse")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StockMovementCorrectionRequest("Cancelamento"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correctedMovementId").value(exitId));

        mockMvc.perform(get("/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(30))
                .andExpect(jsonPath("$.stockStatus").value("NORMAL"));

        mockMvc.perform(get("/reports/movements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntriesQuantity").value(45))
                .andExpect(jsonPath("$.totalExitsQuantity").value(25));

        // Soft delete product with movements
        mockMvc.perform(delete("/products/" + productId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
