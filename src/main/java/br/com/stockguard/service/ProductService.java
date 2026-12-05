package br.com.stockguard.service;

import br.com.stockguard.domain.model.Product;
import br.com.stockguard.dto.request.ProductRequest;
import br.com.stockguard.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// Classe responsável por organizar a operação, transformar os dados em objetos do domínio
// e aplicar as regras de negócio necessárias
@Service
public class ProductService {

    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

   public List<Product> findAll() {
        return productRepository.findAll();
   }

   //public ProductRequest registerProduct(ProductRequest productRequest) {}

}
