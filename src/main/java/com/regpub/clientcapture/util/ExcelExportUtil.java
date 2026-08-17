package com.regpub.clientcapture.util;

import com.regpub.clientcapture.dto.report.ProcessorEntryExportRow;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExcelExportUtil {

    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private ExcelExportUtil() {
    }

    public static byte[] generateProcessorEntryExcel(List<ProcessorEntryExportRow> rows) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Processor Entries");

            String[] headers = {
                    "Entry ID", "Task ID", "Status", "Country", "State", "Condition", "Assigned At", "Modified At", "Completed At", "Time Taken",
                    "Processor", "Processor Email", "Company", "Company Size", "Therapeutic Areas", "Key Regions", "Comments",
                    "Reg Ops", "Reg Affairs", "IT Digital", "Late Stage", "Filing Windows", "Health Authority", "eCTD Version",
                    "Modernization Goals", "Existing Toolset", "MA", "Lean Team", "Job Postings",
                    "Contact Designation", "Contact Name", "Email", "Phone", "LinkedIn", "Created At"
            };

            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (ProcessorEntryExportRow r : rows) {
                Row row = sheet.createRow(rowNum++);
                int col = 0;
                row.createCell(col++).setCellValue(nvl(r.getEntryId()));
                row.createCell(col++).setCellValue(nvl(r.getTaskId()));
                row.createCell(col++).setCellValue(nvl(r.getTaskStatus()));
                row.createCell(col++).setCellValue(nvl(r.getCountry()));
                row.createCell(col++).setCellValue(nvl(r.getState()));
                row.createCell(col++).setCellValue(nvl(r.getCondition()));
                row.createCell(col++).setCellValue(r.getAssignedAt() != null ? r.getAssignedAt().format(DT_FORMAT) : "");
                row.createCell(col++).setCellValue(r.getModifiedAt() != null ? r.getModifiedAt().format(DT_FORMAT) : "");
                row.createCell(col++).setCellValue(r.getCompletedAt() != null ? r.getCompletedAt().format(DT_FORMAT) : "");
                row.createCell(col++).setCellValue(nvl(r.getTimeTaken()));
                row.createCell(col++).setCellValue(nvl(r.getProcessorName()));
                row.createCell(col++).setCellValue(nvl(r.getProcessorEmail()));
                row.createCell(col++).setCellValue(nvl(r.getCompanyName()));
                row.createCell(col++).setCellValue(nvl(r.getCompanySize()));
                row.createCell(col++).setCellValue(nvl(r.getTherapeuticAreas()));
                row.createCell(col++).setCellValue(nvl(r.getKeyRegions()));
                row.createCell(col++).setCellValue(nvl(r.getComments()));
                row.createCell(col++).setCellValue(nvl(r.getRegOps()));
                row.createCell(col++).setCellValue(nvl(r.getRegAffairs()));
                row.createCell(col++).setCellValue(nvl(r.getItDigital()));
                row.createCell(col++).setCellValue(nvl(r.getLateStage()));
                row.createCell(col++).setCellValue(nvl(r.getFilingWindows()));
                row.createCell(col++).setCellValue(nvl(r.getHealthAuthority()));
                row.createCell(col++).setCellValue(nvl(r.getEctdVersion()));
                row.createCell(col++).setCellValue(nvl(r.getModernizationGoals()));
                row.createCell(col++).setCellValue(nvl(r.getExistingToolset()));
                row.createCell(col++).setCellValue(nvl(r.getMa()));
                row.createCell(col++).setCellValue(nvl(r.getLeanTeam()));
                row.createCell(col++).setCellValue(nvl(r.getJobPostings()));
                row.createCell(col++).setCellValue(nvl(r.getContactDesignation()));
                row.createCell(col++).setCellValue(nvl(r.getContactName()));
                row.createCell(col++).setCellValue(nvl(r.getEmail()));
                row.createCell(col++).setCellValue(nvl(r.getPhone()));
                row.createCell(col++).setCellValue(nvl(r.getLinkedIn()));
                row.createCell(col++).setCellValue(r.getCreatedAt() != null ? r.getCreatedAt().format(DT_FORMAT) : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Error generating processor entry Excel", ex);
        }
    }

    private static String nvl(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
