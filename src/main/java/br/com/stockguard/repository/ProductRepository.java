package br.com.stockguard.repository;

import br.com.stockguard.domain.model.Product;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

// Classe responsável por salvar e consultar produtos
@Repository
public class ProductRepository {

    private final List<Product> products = new ArrayList<>();

    public Product save(Product product) {
        products.add(product);
        return product;
    }

    public List<Product> findAll() {
        return List.copyOf(products);
    }

}
