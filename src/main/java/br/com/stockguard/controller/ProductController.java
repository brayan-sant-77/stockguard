package br.com.stockguard.controller;

import br.com.stockguard.domain.model.Product;
import br.com.stockguard.dto.request.ProductRequest;
import br.com.stockguard.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//Recebe um JSON e o transforma em um ProductRequest
@RestController
@RequestMapping("/products")
public class ProductController {

    // injeção de dependência
    private final ProductService productService;

    // recebendo a injeção de dependência via construtor da classe
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {

        List<Product> products = productService.findAll();
        return ResponseEntity.ok(products);

    }

    @PostMapping
    public ResponseEntity<ProductRequest> createProduct(@RequestBody ProductRequest request) {
        ProductRequest registered = productService.registerProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(registered);
    }
}
