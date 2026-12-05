package br.com.stockguard.controller;

import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = List.of(
                new Product("Produto 1", "Descrição do Produto 1", "P001",
                        new BigDecimal("10.00"), 100, 10, new Category("Categoria A")),

                new Product("Produto 2", "Descrição do Produto 2", "P002",
                        new BigDecimal("20.00"), 50, 5, new Category("Categoria B")),

                new Product("Produto 3", "Descrição do Produto 3", "P003",
                        new BigDecimal("30.00"), 200, 20, new Category("Categoria C"))
        );

        return ResponseEntity.ok(products);
    }
}
