package com.lifeline.util;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility for parsing, converting, and formatting dates across views and JDBC layers.
 */
public final class DateUtil {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DISPLAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy");
    public static final DateTimeFormatter DISPLAY_DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private DateUtil() {
        // Utility class
    }

    public static LocalDate parseLocalDate(String str) {
        if (ValidationUtil.isBlank(str)) return null;
        try {
            return LocalDate.parse(str.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static Date toSqlDate(LocalDate localDate) {
        return localDate == null ? null : Date.valueOf(localDate);
    }

    public static LocalDate toLocalDate(Date sqlDate) {
        return sqlDate == null ? null : sqlDate.toLocalDate();
    }

    public static Timestamp toSqlTimestamp(LocalDateTime localDateTime) {
        return localDateTime == null ? null : Timestamp.valueOf(localDateTime);
    }

    public static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "N/A" : date.format(DISPLAY_DATE_FORMATTER);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "N/A" : dateTime.format(DISPLAY_DATETIME_FORMATTER);
    }

    public static String formatSqlDate(Date date) {
        if (date == null) return "N/A";
        return date.toLocalDate().format(DISPLAY_DATE_FORMATTER);
    }

    public static String formatSqlTimestamp(Timestamp ts) {
        if (ts == null) return "N/A";
        return ts.toLocalDateTime().format(DISPLAY_DATETIME_FORMATTER);
    }
}
