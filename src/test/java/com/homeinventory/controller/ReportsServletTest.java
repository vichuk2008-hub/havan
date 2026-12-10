package com.homeinventory.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportsServletTest {
    @Test
    void protectsFormulaCellsEvenWhenTheyStartWithWhitespaceOrControlCharacters() {
        assertEquals("'  =1+1", ReportsServlet.sanitizeCsvCell("  =1+1"));
        assertEquals("'\t@SUM(A1:A2)", ReportsServlet.sanitizeCsvCell("\t@SUM(A1:A2)"));
    }

    @Test
    void leavesOrdinaryCsvValuesUnchanged() {
        assertEquals("Coffee maker", ReportsServlet.sanitizeCsvCell("Coffee maker"));
        assertEquals("", ReportsServlet.sanitizeCsvCell(null));
    }
}
