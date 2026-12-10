package br.com.stockguard.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CnpjValidatorTest {

    private final CnpjValidator validator = new CnpjValidator();

    @Test
    void shouldAcceptValidFormattedAndUnformattedCnpj() {
        assertTrue(validator.isValid("11.222.333/0001-81", null));
        assertTrue(validator.isValid("11222333000181", null));
        assertTrue(validator.isValid("04.252.011/0001-10", null));
    }

    @Test
    void shouldDelegateBlankAndNullToNotBlank() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("   ", null));
    }

    @Test
    void shouldRejectInvalidCnpj() {
        assertFalse(validator.isValid("11.222.333/0001-82", null));
        assertFalse(validator.isValid("11111111111111", null));
        assertFalse(validator.isValid("1234567890", null));
        assertFalse(CnpjValidator.isValidCnpj(null));
    }

    @Test
    void shouldNormalizeCnpjToDigitsOnly() {
        assertEquals("11222333000181", CnpjValidator.normalize("11.222.333/0001-81"));
        assertNull(CnpjValidator.normalize(null));
    }
}
