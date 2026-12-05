package br.com.stockguard.dto.request;

import br.com.stockguard.domain.model.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {
    private String name;
    private String description;
    private String code;
    private BigDecimal price;
    private int stockQuantity;
    private int minimumStock;
    private CategoryRequest category;
}
