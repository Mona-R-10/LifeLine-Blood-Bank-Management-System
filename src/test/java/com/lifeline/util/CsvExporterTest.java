package com.lifeline.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvExporterTest {

    @Test
    @DisplayName("Should escape commas and quotes according to RFC 4180")
    void testStandardCsvEscaping() {
        assertEquals("Normal Text", CsvExporter.escapeCell("Normal Text"));
        assertEquals("\"Doe, John\"", CsvExporter.escapeCell("Doe, John"));
        assertEquals("\"Line with \"\"quotes\"\" inside\"", CsvExporter.escapeCell("Line with \"quotes\" inside"));
        assertEquals("\"Multi\nLine\"", CsvExporter.escapeCell("Multi\nLine"));
    }

    @Test
    @DisplayName("Should protect against CSV formula injection by neutralizing triggers (=, +, -, @, \\t)")
    void testFormulaInjectionMitigation() {
        // Excel / Calc command execution attempts
        String maliciousFormula1 = "=cmd|' /C calc'!A0";
        String escaped1 = CsvExporter.escapeCell(maliciousFormula1);
        assertTrue(escaped1.startsWith("\"'="), "Formula starting with = must be prepended with a neutralizing single quote");

        String maliciousFormula2 = "+12345";
        String escaped2 = CsvExporter.escapeCell(maliciousFormula2);
        assertTrue(escaped2.startsWith("\"'+"), "Formula starting with + must be prepended with a single quote");

        String maliciousFormula3 = "-2+5+cmd|' /C calc'!A0";
        String escaped3 = CsvExporter.escapeCell(maliciousFormula3);
        assertTrue(escaped3.startsWith("\"'-"), "Formula starting with - must be prepended with a single quote");

        String maliciousFormula4 = "@SUM(A1:A10)";
        String escaped4 = CsvExporter.escapeCell(maliciousFormula4);
        assertTrue(escaped4.startsWith("\"'@"), "Formula starting with @ must be prepended with a single quote");
    }

    @Test
    @DisplayName("Should export complete table with headers and rows")
    void testFullCsvExport() throws Exception {
        StringWriter writer = new StringWriter();
        List<String> headers = Arrays.asList("Donor ID", "Full Name", "Blood Group");
        List<List<String>> rows = Arrays.asList(
                Arrays.asList("1", "Aarav Sharma", "O+"),
                Arrays.asList("2", "Patel, Priya", "A+")
        );

        CsvExporter.writeCsv(writer, headers, rows);
        String output = writer.toString();

        assertTrue(output.contains("Donor ID,Full Name,Blood Group"));
        assertTrue(output.contains("1,Aarav Sharma,O+"));
        assertTrue(output.contains("2,\"Patel, Priya\",A+"));
    }
}
