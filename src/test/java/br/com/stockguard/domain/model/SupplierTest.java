package br.com.stockguard.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SupplierTest {
    @Test
    void shouldCreateSupplierWithPhoneAndGetters() {
        Supplier supplier = new Supplier("Distribuidora X", "12.345.678/0001-90",
                "contato@x.com", "(11) 99999-0000");

        assertNull(supplier.getId());
        assertEquals("Distribuidora X", supplier.getCompanyName());
        assertEquals("12.345.678/0001-90", supplier.getCnpj());
        assertEquals("contato@x.com", supplier.getEmail());
        assertEquals("(11) 99999-0000", supplier.getPhone());
    }

    @Test
    void shouldCreateSupplierWithOptionalPhone() {
        Supplier supplier = new Supplier("Distribuidora X", "123", "contato@x.com");

        assertEquals("Distribuidora X", supplier.getCompanyName());
        assertEquals("123", supplier.getCnpj());
        assertEquals("contato@x.com", supplier.getEmail());
        assertNull(supplier.getPhone());
    }

    @Test
    void shouldRejectInvalidRequiredValues() {
        assertThrows(NullPointerException.class,
                () -> new Supplier(null, "123", "contato@x.com"));
        assertThrows(IllegalArgumentException.class,
                () -> new Supplier(" ", "123", "contato@x.com"));
        assertThrows(NullPointerException.class,
                () -> new Supplier("Distribuidora", null, "contato@x.com"));
        assertThrows(IllegalArgumentException.class,
                () -> new Supplier("Distribuidora", " ", "contato@x.com"));
        assertThrows(NullPointerException.class,
                () -> new Supplier("Distribuidora", "123", null));
        assertThrows(IllegalArgumentException.class,
                () -> new Supplier("Distribuidora", "123", " "));
    }
}
