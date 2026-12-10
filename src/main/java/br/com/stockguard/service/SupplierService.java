package br.com.stockguard.service;

import br.com.stockguard.domain.model.Supplier;
import br.com.stockguard.dto.request.SupplierRequest;
import br.com.stockguard.dto.response.SupplierResponse;
import br.com.stockguard.exception.DuplicateSupplierCnpjException;
import br.com.stockguard.exception.SupplierInUseException;
import br.com.stockguard.exception.SupplierNotFoundException;
import br.com.stockguard.mapper.SupplierMapper;
import br.com.stockguard.repository.ProductRepository;
import br.com.stockguard.repository.SupplierRepository;
import br.com.stockguard.validation.CnpjValidator;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final SupplierMapper supplierMapper;

    public SupplierService(SupplierRepository supplierRepository,
                           ProductRepository productRepository,
                           SupplierMapper supplierMapper) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.supplierMapper = supplierMapper;
    }

    @Transactional
    public SupplierResponse register(SupplierRequest request) {
        String normalizedCnpj = CnpjValidator.normalize(request.cnpj());
        if (supplierRepository.existsByCnpj(normalizedCnpj)) {
            throw new DuplicateSupplierCnpjException(normalizedCnpj);
        }
        Supplier saved = supplierRepository.save(supplierMapper.toEntity(request));
        return supplierMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SupplierResponse> findAll() {
        return supplierRepository.findAll(Sort.by(Sort.Direction.ASC, "companyName")).stream()
                .map(supplierMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SupplierResponse findById(Long id) {
        Supplier supplier = findEntityById(id);
        return supplierMapper.toResponse(supplier);
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest request) {
        Supplier supplier = findEntityById(id);
        String normalizedCnpj = CnpjValidator.normalize(request.cnpj());
        if (supplierRepository.existsByCnpjAndIdNot(normalizedCnpj, id)) {
            throw new DuplicateSupplierCnpjException(normalizedCnpj);
        }
        supplier.update(request.companyName(), normalizedCnpj, request.email(), request.phone());
        Supplier updated = supplierRepository.save(supplier);
        return supplierMapper.toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        Supplier supplier = findEntityById(id);
        if (productRepository.existsBySuppliersId(id)) {
            throw new SupplierInUseException(id);
        }
        supplierRepository.delete(supplier);
    }

    private Supplier findEntityById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }
}
