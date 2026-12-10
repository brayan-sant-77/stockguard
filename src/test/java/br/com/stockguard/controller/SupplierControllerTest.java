package br.com.stockguard.controller;

import br.com.stockguard.dto.request.SupplierRequest;
import br.com.stockguard.dto.response.SupplierResponse;
import br.com.stockguard.exception.DuplicateSupplierCnpjException;
import br.com.stockguard.exception.SupplierInUseException;
import br.com.stockguard.exception.SupplierNotFoundException;
import br.com.stockguard.service.SupplierService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SupplierController.class)
class SupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SupplierService supplierService;

    @Test
    void shouldCreateListGetUpdateAndDeleteSupplier() throws Exception {
        SupplierResponse response = new SupplierResponse(
                1L, "Distribuidora Brasil", "11222333000181", "contato@brasil.com", "(11) 99999-0000");

        when(supplierService.register(any(SupplierRequest.class))).thenReturn(response);
        when(supplierService.findAll()).thenReturn(List.of(response));
        when(supplierService.findById(1L)).thenReturn(response);
        when(supplierService.update(eq(1L), any(SupplierRequest.class))).thenReturn(response);
        doNothing().when(supplierService).delete(1L);

        SupplierRequest validRequest = new SupplierRequest(
                "Distribuidora Brasil", "11.222.333/0001-81", "contato@brasil.com", "(11) 99999-0000");

        mockMvc.perform(post("/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cnpj").value("11222333000181"));

        mockMvc.perform(get("/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/suppliers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Distribuidora Brasil"));

        mockMvc.perform(put("/suppliers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/suppliers/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectInvalidCnpjAndHandleConflicts() throws Exception {
        SupplierRequest invalidCnpj = new SupplierRequest(
                "Distribuidora", "11.222.333/0001-99", "contato@brasil.com", null);

        mockMvc.perform(post("/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCnpj)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));

        SupplierRequest validRequest = new SupplierRequest(
                "Distribuidora Brasil", "11.222.333/0001-81", "contato@brasil.com", null);

        when(supplierService.register(any(SupplierRequest.class)))
                .thenThrow(new DuplicateSupplierCnpjException("11222333000181"));
        mockMvc.perform(post("/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_RESOURCE"));

        when(supplierService.findById(99L)).thenThrow(new SupplierNotFoundException(99L));
        mockMvc.perform(get("/suppliers/99"))
                .andExpect(status().isNotFound());

        doThrow(new SupplierInUseException(1L)).when(supplierService).delete(1L);
        mockMvc.perform(delete("/suppliers/1"))
                .andExpect(status().isConflict());
    }
}
