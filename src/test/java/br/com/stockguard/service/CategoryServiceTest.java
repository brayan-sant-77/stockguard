package br.com.stockguard.service;

import br.com.stockguard.domain.model.Category;
import br.com.stockguard.dto.request.CategoryRequest;
import br.com.stockguard.dto.response.CategoryResponse;
import br.com.stockguard.exception.CategoryInUseException;
import br.com.stockguard.exception.CategoryNotFoundException;
import br.com.stockguard.exception.DuplicateCategoryNameException;
import br.com.stockguard.mapper.CategoryMapper;
import br.com.stockguard.repository.CategoryRepository;
import br.com.stockguard.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepository, productRepository, new CategoryMapper());
    }

    @Test
    void shouldRegisterAndRejectDuplicateCategory() {
        when(categoryRepository.existsByNameIgnoreCase("Alimentos")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> {
            Category c = inv.getArgument(0);
            ReflectionTestUtils.setField(c, "id", 1L);
            return c;
        });

        CategoryResponse response = categoryService.register(new CategoryRequest(" Alimentos ", "Comidas"));
        assertEquals(1L, response.id());
        assertEquals("Alimentos", response.name());

        when(categoryRepository.existsByNameIgnoreCase("Alimentos")).thenReturn(true);
        assertThrows(DuplicateCategoryNameException.class,
                () -> categoryService.register(new CategoryRequest("Alimentos", null)));
    }

    @Test
    void shouldFindAllUpdateAndDeleteCategory() {
        Category category = new Category("Bebidas", "Sucos e águas");
        ReflectionTestUtils.setField(category, "id", 2L);

        when(categoryRepository.findAll(any(Sort.class))).thenReturn(List.of(category));
        assertEquals(1, categoryService.findAll().size());

        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Bebidas Geladas", 2L)).thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);

        CategoryResponse updated = categoryService.update(2L, new CategoryRequest("Bebidas Geladas", "Atualizada"));
        assertEquals("Bebidas Geladas", updated.name());

        when(productRepository.existsByCategoryId(2L)).thenReturn(true);
        assertThrows(CategoryInUseException.class, () -> categoryService.delete(2L));

        when(productRepository.existsByCategoryId(2L)).thenReturn(false);
        categoryService.delete(2L);
        verify(categoryRepository).delete(category);

        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class, () -> categoryService.findById(99L));
    }
}
