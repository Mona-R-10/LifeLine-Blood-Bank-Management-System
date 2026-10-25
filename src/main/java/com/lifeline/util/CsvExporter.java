package com.lifeline.util;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

/**
 * Utility for exporting data to RFC 4180 compliant CSV format,
 * with strict defense against spreadsheet formula injection (CSV Injection).
 */
public final class CsvExporter {

    private static final String FORMULA_TRIGGERS = "=+-@\t\r";

    private CsvExporter() {
        // Utility class
    }

    /**
     * Sanitizes and escapes a single CSV cell value.
     * Prevents CSV Formula Injection (Excel / LibreOffice DDE code execution).
     */
    public static String escapeCell(String value) {
        if (value == null) {
            return "";
        }

        String sanitized = value;

        // Formula injection mitigation: prepend single quote if the first character is an operator
        if (!sanitized.isEmpty() && FORMULA_TRIGGERS.indexOf(sanitized.charAt(0)) >= 0) {
            sanitized = "'" + sanitized;
        }

        // Check if value contains special CSV characters requiring quotes
        boolean needsQuotes = sanitized.contains(",") ||
                              sanitized.contains("\"") ||
                              sanitized.contains("\n") ||
                              sanitized.contains("\r") ||
                              sanitized.startsWith("'");

        if (needsQuotes) {
            sanitized = "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }

        return sanitized;
    }

    /**
     * Writes a CSV row (list of column values) to the given Writer.
     */
    public static void writeRow(Writer writer, List<String> row) throws IOException {
        if (row == null) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < row.size(); i++) {
            sb.append(escapeCell(row.get(i)));
            if (i < row.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("\r\n");
        writer.write(sb.toString());
    }

    /**
     * Writes an entire table of CSV rows (headers + data rows).
     */
    public static void writeCsv(Writer writer, List<String> headers, List<List<String>> rows) throws IOException {
        if (headers != null && !headers.isEmpty()) {
            writeRow(writer, headers);
        }
        if (rows != null) {
            for (List<String> row : rows) {
                writeRow(writer, row);
            }
        }
        writer.flush();
    }
}
