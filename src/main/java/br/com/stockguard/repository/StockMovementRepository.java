package br.com.stockguard.repository;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.StockMovement;

import java.util.ArrayList;
import java.util.List;

import static com.google.common.base.Preconditions.checkNotNull;

// essa classe será responsável pelo armazenamento e recuperação dos registros
public class StockMovementRepository {
    private final List<StockMovement> movements = new ArrayList<>();

    // Salva as movimentações
    public void save(StockMovement movement) {
        checkNotNull(movement, "Não é possível realizar uma movimentação nula!");
        movements.add(movement);
    }

    // Retorna movimentações registradas no repositório
    public List<StockMovement> findAllMovements() {
        return List.copyOf(movements);
    }

    // Busca movimentações associadas ao produto informado.
    public List<StockMovement> findByProduct(Product product) {
        checkNotNull(product, "O produto não pode ser nulo");

        return movements.stream()
                .filter(movement -> movement.getProduct().equals(product))
                .toList();
    }

    // Busca movimentações associadas ao tipo informado
    public List<StockMovement> findByType(TypeOfMovement type) {
        checkNotNull(type, "O tipo da movimentação não pode ser nula");
        return movements.stream()
                .filter(movement -> movement.getType() == type).toList();
    }
}
