package com.regpub.clientcapture.util;

import com.regpub.clientcapture.dto.report.ProcessorEntryExportRow;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExcelExportUtilTest {

    @Test
    @DisplayName("Empty list produces header row only")
    void emptyList_headersOnly() throws Exception {
        byte[] result = ExcelExportUtil.generateProcessorEntryExcel(Collections.emptyList());
        assertNotNull(result);
        assertTrue(result.length > 0);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet = wb.getSheetAt(0);
            assertEquals("Processor Entries", sheet.getSheetName());
            // Header row exists
            assertNotNull(sheet.getRow(0));
            assertEquals("Entry ID", sheet.getRow(0).getCell(0).getStringCellValue());
            // No data rows
            assertNull(sheet.getRow(1));
        }
    }

    @Test
    @DisplayName("Populated rows are correctly written")
    void populatedRows() throws Exception {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        row.setTaskId(42L);
        row.setCountry("USA");
        row.setState("California");
        row.setCondition("Cancer");
        row.setAssignedAt(LocalDateTime.of(2025, 6, 15, 8, 0));
        row.setModifiedAt(LocalDateTime.of(2025, 6, 15, 12, 0));
        row.setCompletedAt(LocalDateTime.of(2025, 6, 16, 18, 30));
        row.setTimeTaken("1d 6h 30m");
        row.setProcessorName("Alice");
        row.setProcessorEmail("alice@test.com");
        row.setCompanyName("BioGen");
        row.setCompanySize("Medium");
        row.setTherapeuticAreas("Oncology");
        row.setContactName("Bob");
        row.setEmail("bob@test.com");
        row.setPhone("555-1234");
        row.setLinkedIn("linkedin.com/bob");

        byte[] result = ExcelExportUtil.generateProcessorEntryExcel(List.of(row));

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet = wb.getSheetAt(0);
            Row dataRow = sheet.getRow(1);
            assertNotNull(dataRow);
            assertEquals("42", dataRow.getCell(1).getStringCellValue());
            assertEquals("USA", dataRow.getCell(3).getStringCellValue());
            assertEquals("California", dataRow.getCell(4).getStringCellValue());
            assertEquals("Cancer", dataRow.getCell(5).getStringCellValue());
            assertEquals("15-Jun-2025 08:00", dataRow.getCell(6).getStringCellValue());
            assertEquals("15-Jun-2025 12:00", dataRow.getCell(7).getStringCellValue());
            assertEquals("16-Jun-2025 18:30", dataRow.getCell(8).getStringCellValue());
            assertEquals("Alice", dataRow.getCell(10).getStringCellValue());
            assertEquals("linkedin.com/bob", dataRow.getCell(33).getStringCellValue());
        }
    }

    @Test
    @DisplayName("Null fields produce empty strings")
    void nullFields() throws Exception {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();
        // All fields null

        byte[] result = ExcelExportUtil.generateProcessorEntryExcel(List.of(row));

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet = wb.getSheetAt(0);
            Row dataRow = sheet.getRow(1);
            assertNotNull(dataRow);
            assertEquals("", dataRow.getCell(0).getStringCellValue());
            assertEquals("", dataRow.getCell(1).getStringCellValue());
            assertEquals("", dataRow.getCell(7).getStringCellValue()); // null date → ""
        }
    }

    @Test
    @DisplayName("Multiple rows are written correctly")
    void multipleRows() throws Exception {
        ProcessorEntryExportRow row1 = new ProcessorEntryExportRow();
        row1.setTaskId(1L);
        row1.setCountry("India");

        ProcessorEntryExportRow row2 = new ProcessorEntryExportRow();
        row2.setTaskId(2L);
        row2.setCountry("Germany");

        byte[] result = ExcelExportUtil.generateProcessorEntryExcel(List.of(row1, row2));

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet = wb.getSheetAt(0);
            assertNotNull(sheet.getRow(1));
            assertNotNull(sheet.getRow(2));
            assertEquals("India", sheet.getRow(1).getCell(3).getStringCellValue());
            assertEquals("Germany", sheet.getRow(2).getCell(3).getStringCellValue());
        }
    }
}
