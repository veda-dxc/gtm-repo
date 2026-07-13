package com.regpub.clientcapture.util;

import com.regpub.clientcapture.dto.report.ReportResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.util.List;

public class ExcelExportUtil {

    public static byte[] generateExcel(List<ReportResponse> reports) {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Submissions");

            // ✅ HEADER STYLE
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorders(headerStyle);

            // ✅ NORMAL CELL STYLE
            CellStyle cellStyle = workbook.createCellStyle();
            setBorders(cellStyle);

            String[] columns = {
                    "Task ID", "Client", "Country", "State", "Condition",
                    "Modified At", "Completed At", "Time Taken",
                    "Contact Name", "Email", "Company", "Designation"
            };

            // ✅ HEADER CREATED
            Row header = sheet.createRow(0);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;

            java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

            for (ReportResponse r : reports) {

                Row row = sheet.createRow(rowIdx++);

                createCell(row, 0, r.getTaskId(), cellStyle);
                createCell(row, 1, r.getClientName(), cellStyle);
                createCell(row, 2, r.getCountry(), cellStyle);
                createCell(row, 3, r.getState(), cellStyle);
                createCell(row, 4, r.getCondition(), cellStyle);

                String modifiedStr = "";
                if (r.getModifiedAt() != null) modifiedStr = r.getModifiedAt().format(dtf);
                String endStr = "";
                if (r.getEndAt() != null) endStr = r.getEndAt().format(dtf);

                createCell(row, 5, modifiedStr, cellStyle);
                createCell(row, 6, endStr, cellStyle);
                createCell(row, 7, r.getTimeTaken(), cellStyle);

                createCell(row, 8, r.getContactName(), cellStyle);
                createCell(row, 9, r.getEmail(), cellStyle);
                createCell(row, 10, r.getCompanyName(), cellStyle);
                createCell(row, 11, r.getDesignation(), cellStyle);
            }

            // ✅ Auto adjust columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating Excel file");
        }
    }

    // ✅ Helper Method
    private static void createCell(Row row, int column, Object value, CellStyle style) {

        Cell cell = row.createCell(column);

        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(value != null ? value.toString() : "");
        }

        cell.setCellStyle(style);
    }

    private static void setBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}