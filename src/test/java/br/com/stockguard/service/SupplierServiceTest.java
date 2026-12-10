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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductRepository productRepository;

    private SupplierService supplierService;

    @BeforeEach
    void setUp() {
        supplierService = new SupplierService(supplierRepository, productRepository, new SupplierMapper());
    }

    @Test
    void shouldRegisterWithNormalizedCnpjAndRejectDuplicates() {
        SupplierRequest request = new SupplierRequest(
                "Distribuidora Brasil", "11.222.333/0001-81", "contato@brasil.com", "(11) 99999-0000");

        when(supplierRepository.existsByCnpj("11222333000181")).thenReturn(false);
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(inv -> {
            Supplier s = inv.getArgument(0);
            ReflectionTestUtils.setField(s, "id", 1L);
            return s;
        });

        SupplierResponse response = supplierService.register(request);
        assertEquals(1L, response.id());
        assertEquals("11222333000181", response.cnpj());

        when(supplierRepository.existsByCnpj("11222333000181")).thenReturn(true);
        assertThrows(DuplicateSupplierCnpjException.class, () -> supplierService.register(request));
    }

    @Test
    void shouldFindUpdateAndDeleteSupplier() {
        Supplier supplier = new Supplier("Fornecedor X", "11222333000181", "x@forn.com", null);
        ReflectionTestUtils.setField(supplier, "id", 3L);

        when(supplierRepository.findAll(any(Sort.class))).thenReturn(List.of(supplier));
        assertEquals(1, supplierService.findAll().size());

        when(supplierRepository.findById(3L)).thenReturn(Optional.of(supplier));
        when(supplierRepository.existsByCnpjAndIdNot("04252011000110", 3L)).thenReturn(false);
        when(supplierRepository.save(supplier)).thenReturn(supplier);

        SupplierResponse updated = supplierService.update(3L,
                new SupplierRequest("Fornecedor X Updated", "04.252.011/0001-10", "novo@forn.com", "119999"));
        assertEquals("04252011000110", updated.cnpj());

        when(productRepository.existsBySuppliersId(3L)).thenReturn(true);
        assertThrows(SupplierInUseException.class, () -> supplierService.delete(3L));

        when(productRepository.existsBySuppliersId(3L)).thenReturn(false);
        supplierService.delete(3L);
        verify(supplierRepository).delete(supplier);

        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(SupplierNotFoundException.class, () -> supplierService.findById(99L));
    }
}
