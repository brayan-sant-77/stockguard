package br.com.stockguard.mapper;

import br.com.stockguard.domain.model.Supplier;
import br.com.stockguard.dto.request.SupplierRequest;
import br.com.stockguard.dto.response.SupplierResponse;
import br.com.stockguard.validation.CnpjValidator;
import org.springframework.stereotype.Component;

@Component
public class SupplierMapper {

    public Supplier toEntity(SupplierRequest request) {
        return new Supplier(
                request.companyName(),
                CnpjValidator.normalize(request.cnpj()),
                request.email(),
                request.phone()
        );
    }

    public SupplierResponse toResponse(Supplier supplier) {
        return new SupplierResponse(
                supplier.getId(),
                supplier.getCompanyName(),
                supplier.getCnpj(),
                supplier.getEmail(),
                supplier.getPhone()
        );
    }
}
