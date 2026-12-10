package br.com.stockguard.mapper;

import br.com.stockguard.domain.model.StockMovement;
import br.com.stockguard.dto.response.StockMovementResponse;
import org.springframework.stereotype.Component;

@Component
public class StockMovementMapper {

    public StockMovementResponse toResponse(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getProduct().getName(),
                movement.getProduct().getCode(),
                movement.getType(),
                movement.getQuantity(),
                movement.getDateTime(),
                movement.getObservation(),
                movement.isReversed(),
                movement.getCorrectedMovementId()
        );
    }
}
