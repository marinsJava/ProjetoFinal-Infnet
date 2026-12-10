package com.acme.cars.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CsvServiceTest {

    @Test
    @DisplayName("Células que começam como fórmula ganham apóstrofo")
    void neutralizaFormulas() {
        assertEquals("'=HYPERLINK(\"http://x\")", CsvService.neutralizar("=HYPERLINK(\"http://x\")"));
        assertEquals("'+1+1", CsvService.neutralizar("+1+1"));
        assertEquals("'-2", CsvService.neutralizar("-2"));
        assertEquals("'@SUM(A1)", CsvService.neutralizar("@SUM(A1)"));
    }

    @Test
    @DisplayName("Texto comum, vazio e nulo não mudam")
    void preservaTextoNormal() {
        assertEquals("Golf", CsvService.neutralizar("Golf"));
        assertEquals("", CsvService.neutralizar(""));
        assertNull(CsvService.neutralizar(null));
        assertEquals("Mercedes-Benz", CsvService.neutralizar("Mercedes-Benz"));
    }
}
