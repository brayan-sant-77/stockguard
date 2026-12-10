package br.com.stockguard.controller;

import br.com.stockguard.dto.request.CategoryRequest;
import br.com.stockguard.dto.response.CategoryResponse;
import br.com.stockguard.exception.CategoryInUseException;
import br.com.stockguard.exception.CategoryNotFoundException;
import br.com.stockguard.exception.DuplicateCategoryNameException;
import br.com.stockguard.service.CategoryService;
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

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void shouldCreateListGetUpdateAndDeleteCategory() throws Exception {
        CategoryResponse response = new CategoryResponse(1L, "Alimentos", "Não perecíveis");
        when(categoryService.register(any(CategoryRequest.class))).thenReturn(response);
        when(categoryService.findAll()).thenReturn(List.of(response));
        when(categoryService.findById(1L)).thenReturn(response);
        when(categoryService.update(eq(1L), any(CategoryRequest.class)))
                .thenReturn(new CategoryResponse(1L, "Alimentos Secos", "Grãos"));
        doNothing().when(categoryService).delete(1L);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest("Alimentos", "Não perecíveis"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alimentos"));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alimentos"));

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(put("/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest("Alimentos Secos", "Grãos"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alimentos Secos"));

        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnValidationAndDomainErrors() throws Exception {
        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest("", null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));

        when(categoryService.register(any(CategoryRequest.class)))
                .thenThrow(new DuplicateCategoryNameException("Alimentos"));
        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest("Alimentos", null))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_RESOURCE"));

        when(categoryService.findById(99L)).thenThrow(new CategoryNotFoundException(99L));
        mockMvc.perform(get("/categories/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));

        doThrow(new CategoryInUseException(1L)).when(categoryService).delete(1L);
        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("BUSINESS_RULE_VIOLATION"));
    }
}
