package br.com.stockguard;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    @Test
    void shouldRunMainExample() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output));
            Main.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String printed = output.toString();
        assertTrue(printed.contains("Produto: Arroz 5kg"));
        assertTrue(printed.contains("Quantidade atual: 130"));
        assertTrue(printed.contains("Total de movimentacoes: 4")
                || printed.contains("Total de movimentações: 4"));
        assertTrue(printed.contains("Tipo: ENTRY"));
        assertTrue(printed.contains("Tipo: EXIT"));
    }

    @Test
    void shouldExposeBothMovementTypes() {
        assertEquals(2, br.com.stockguard.domain.enums.TypeOfMovement.values().length);
        assertEquals(br.com.stockguard.domain.enums.TypeOfMovement.ENTRY,
                br.com.stockguard.domain.enums.TypeOfMovement.valueOf("ENTRY"));
        assertEquals(br.com.stockguard.domain.enums.TypeOfMovement.EXIT,
                br.com.stockguard.domain.enums.TypeOfMovement.valueOf("EXIT"));
    }
}
