package br.com.stockguard.controller;

import br.com.stockguard.domain.enums.StockStatus;
import br.com.stockguard.dto.request.ProductRequest;
import br.com.stockguard.dto.request.ProductUpdateRequest;
import br.com.stockguard.dto.response.CategoryResponse;
import br.com.stockguard.dto.response.ProductResponse;
import br.com.stockguard.exception.DuplicateProductCodeException;
import br.com.stockguard.exception.ProductNotFoundException;
import br.com.stockguard.service.ProductService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    private ProductResponse sampleResponse() {
        return new ProductResponse(
                1L,
                "Arroz 5kg",
                "Tipo 1",
                "ARZ-001",
                new BigDecimal("25.90"),
                100,
                20,
                StockStatus.NORMAL,
                true,
                null,
                new CategoryResponse(1L, "Alimentos", null),
                List.of()
        );
    }

    @Test
    void shouldCreateListGetUpdateAndDeleteProduct() throws Exception {
        ProductResponse response = sampleResponse();
        when(productService.registerProduct(any(ProductRequest.class))).thenReturn(response);
        when(productService.findAll(any(), any(), any(), any(), any(), any(), anyBoolean(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(response), PageRequest.of(0, 20), 1));
        when(productService.findById(1L)).thenReturn(response);
        when(productService.findByCode("ARZ-001")).thenReturn(response);
        when(productService.update(eq(1L), any(ProductUpdateRequest.class))).thenReturn(response);
        doNothing().when(productService).delete(1L);

        ProductRequest request = new ProductRequest(
                "Arroz 5kg", "Tipo 1", "ARZ-001", new BigDecimal("25.90"), 100, 20, 1L, Set.of());

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("ARZ-001"));

        mockMvc.perform(get("/products").param("name", "Arroz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].code").value("ARZ-001"));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(get("/products/code/ARZ-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("ARZ-001"));

        ProductUpdateRequest updateRequest = new ProductUpdateRequest(
                "Arroz 5kg", "Tipo 1", new BigDecimal("27.00"), 20, 1L, Set.of());
        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnValidationDuplicateAndNotFoundErrors() throws Exception {
        ProductRequest invalid = new ProductRequest(
                "", null, "", new BigDecimal("-1.00"), -1, -1, null, null);
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));

        ProductRequest valid = new ProductRequest(
                "Arroz 5kg", null, "ARZ-001", BigDecimal.TEN, 10, 5, 1L, null);
        when(productService.registerProduct(any(ProductRequest.class)))
                .thenThrow(new DuplicateProductCodeException("ARZ-001"));
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valid)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_RESOURCE"));

        when(productService.findById(99L)).thenThrow(new ProductNotFoundException(99L));
        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
    }
}
