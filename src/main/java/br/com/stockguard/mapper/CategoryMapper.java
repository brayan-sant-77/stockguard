package br.com.stockguard.mapper;

import br.com.stockguard.domain.model.Category;
import br.com.stockguard.dto.request.CategoryRequest;
import br.com.stockguard.dto.response.CategoryResponse;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toEntity(CategoryRequest request) {
        return new Category(request.name(), request.description());
    }

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}
