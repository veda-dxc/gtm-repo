package com.regpub.clientcapture.util;

import com.regpub.clientcapture.dto.report.ProcessorEntryExportRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvExportUtilTest {

    @Test
    @DisplayName("Empty list produces header only")
    void emptyList_headerOnly() {
        byte[] result = CsvExportUtil.generateProcessorEntryCsv(Collections.emptyList());
        String csv = new String(result);
        assertTrue(csv.startsWith("Entry ID,Task ID,Status,Country,State,Condition,"));
        // Only header line + trailing newline
        assertEquals(1, csv.trim().split("\n").length);
    }

    @Test
    @DisplayName("Single row with all fields populated")
    void singleRow_allFields() {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        row.setTaskId(1L);
        row.setCountry("India");
        row.setState("Maharashtra");
        row.setCondition("Diabetes");
        row.setAssignedAt(LocalDateTime.of(2025, 3, 14, 8, 0));
        row.setModifiedAt(LocalDateTime.of(2025, 3, 15, 10, 30));
        row.setCompletedAt(LocalDateTime.of(2025, 3, 16, 14, 45));
        row.setTimeTaken("1d 4h 15m");
        row.setProcessorName("John Doe");
        row.setProcessorEmail("john@test.com");
        row.setCompanyName("Pharma Inc");
        row.setCompanySize("Large");
        row.setTherapeuticAreas("Oncology");
        row.setContactName("Jane Smith");
        row.setEmail("jane@test.com");
        row.setPhone("1234567890");
        row.setLinkedIn("linkedin.com/jane");

        byte[] result = CsvExportUtil.generateProcessorEntryCsv(List.of(row));
        String csv = new String(result);
        String[] lines = csv.split("\n");

        assertEquals(2, lines.length);
        assertTrue(lines[1].contains("India"));
        assertTrue(lines[1].contains("Maharashtra"));
        assertTrue(lines[1].contains("14-Mar-2025 08:00"));
        assertTrue(lines[1].contains("15-Mar-2025 10:30"));
        assertTrue(lines[1].contains("16-Mar-2025 14:45"));
        assertTrue(lines[1].contains("linkedin.com/jane"));
    }

    @Test
    @DisplayName("Null fields produce empty values")
    void nullFields_emptyValues() {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        row.setTaskId(null);
        row.setCountry(null);
        row.setModifiedAt(null);
        row.setCompletedAt(null);

        byte[] result = CsvExportUtil.generateProcessorEntryCsv(List.of(row));
        String csv = new String(result);
        String dataLine = csv.split("\n")[1];
        // Should have commas with empty values, no NPE
        assertNotNull(dataLine);
        assertTrue(dataLine.contains(",,"));
    }

    @Test
    @DisplayName("CSV escaping - commas in values")
    void escapingCommas() {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        row.setCompanyName("Pharma, Inc.");
        row.setTaskId(1L);

        byte[] result = CsvExportUtil.generateProcessorEntryCsv(List.of(row));
        String csv = new String(result);
        // Value with comma should be quoted
        assertTrue(csv.contains("\"Pharma, Inc.\""));
    }

    @Test
    @DisplayName("CSV escaping - quotes in values")
    void escapingQuotes() {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        row.setCompanyName("Company \"XYZ\"");
        row.setTaskId(2L);

        byte[] result = CsvExportUtil.generateProcessorEntryCsv(List.of(row));
        String csv = new String(result);
        // Quotes should be doubled and enclosed
        assertTrue(csv.contains("\"Company \"\"XYZ\"\"\""));
    }

    @Test
    @DisplayName("CSV escaping - newlines in values")
    void escapingNewlines() {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        row.setContactName("Line1\nLine2");
        row.setTaskId(3L);

        byte[] result = CsvExportUtil.generateProcessorEntryCsv(List.of(row));
        String csv = new String(result);
        assertTrue(csv.contains("\"Line1\nLine2\""));
    }

    @Test
    @DisplayName("Date formatting pattern dd-MMM-yyyy HH:mm")
    void dateFormatting() {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        row.setModifiedAt(LocalDateTime.of(2026, 1, 5, 9, 5));
        row.setCompletedAt(LocalDateTime.of(2026, 12, 25, 23, 59));
        row.setTaskId(4L);

        byte[] result = CsvExportUtil.generateProcessorEntryCsv(List.of(row));
        String csv = new String(result);
        assertTrue(csv.contains("05-Jan-2026 09:05"));
        assertTrue(csv.contains("25-Dec-2026 23:59"));
    }
}
