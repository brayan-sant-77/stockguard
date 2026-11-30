package br.com.stockguard;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.StockMovement;
import br.com.stockguard.repository.StockMovementRepository;
import br.com.stockguard.service.StockService;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // 1. Criar categoria
        Category category = new Category("Alimentos", "Produtos alimentícios");

        // 2. Criar produto
        Product product = new Product(
                "Arroz 5kg",
                "Arroz tipo 1",
                "ARZ001",
                new BigDecimal("25.90"),
                100,
                20,
                category
        );

        // 3. Criar repositório
        StockMovementRepository repository = new StockMovementRepository();

        // 4. Criar serviço com injeção de dependência
        StockService stockService = new StockService(repository);

        // 5. Registrar movimentações
        stockService.registerEntry(product, 50, "Reposição de estoque");

        stockService.registerExit(product, 30, "Venda de produtos");

        stockService.registerEntry(product, 20, "Nova reposição");

        stockService.registerExit(product, 10, "Venda de produtos");

        // 6. Exibir estoque atual
        System.out.println("========== ESTOQUE ==========");
        System.out.println("Produto: " + product.getName());
        System.out.println("Quantidade atual: " + product.getStockQuantity());

        // 7. Consultar todas as movimentações
        System.out.println("\n========== HISTÓRICO ==========");

        List<StockMovement> movements = repository.findAllMovements();

        for (StockMovement movement : movements) {
            System.out.println(
                    "Tipo: " + movement.getType()
                            + " | Quantidade: " + movement.getQuantity()
                            + " | Data: " + movement.getDateTime()
                            + " | Observação: " + movement.getObservation()
            );
        }

        // 8. Consultar movimentações de entrada
        System.out.println("\n========== ENTRADAS ==========");

        List<StockMovement> entries = repository.findByType(TypeOfMovement.ENTRY);

        for (StockMovement movement : entries) {
            System.out.println(
                    movement.getType() + " - " + movement.getQuantity()
            );
        }

        // 9. Consultar movimentações do produto
        System.out.println("\n========== MOVIMENTAÇÕES DO PRODUTO ==========");

        List<StockMovement> productMovements = repository.findByProduct(product);

        System.out.println("Total de movimentações: " + productMovements.size());
    }
}
