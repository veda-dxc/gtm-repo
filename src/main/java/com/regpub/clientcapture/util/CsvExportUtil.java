package com.regpub.clientcapture.util;

import com.regpub.clientcapture.dto.report.ProcessorEntryExportRow;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class CsvExportUtil {

    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private CsvExportUtil() {
    }

    public static byte[] generateProcessorEntryCsv(List<ProcessorEntryExportRow> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("Entry ID,Task ID,Status,Country,State,Condition,Assigned At,Modified At,Completed At,Time Taken,");
        sb.append("Processor,Processor Email,Company,Company Size,Therapeutic Areas,Key Regions,Comments,");
        sb.append("Reg Ops,Reg Affairs,IT Digital,Late Stage,Filing Windows,Health Authority,eCTD Version,");
        sb.append("Modernization Goals,Existing Toolset,MA,Lean Team,Job Postings,");
        sb.append("Contact Designation,Contact Name,Email,Phone,LinkedIn,Created At\n");

        for (ProcessorEntryExportRow r : rows) {
            append(sb, r.getEntryId());
            append(sb, r.getTaskId());
            append(sb, r.getTaskStatus());
            append(sb, r.getCountry());
            append(sb, r.getState());
            append(sb, r.getCondition());
            append(sb, r.getAssignedAt() != null ? r.getAssignedAt().format(DT_FORMAT) : "");
            append(sb, r.getModifiedAt() != null ? r.getModifiedAt().format(DT_FORMAT) : "");
            append(sb, r.getCompletedAt() != null ? r.getCompletedAt().format(DT_FORMAT) : "");
            append(sb, r.getTimeTaken());
            append(sb, r.getProcessorName());
            append(sb, r.getProcessorEmail());
            append(sb, r.getCompanyName());
            append(sb, r.getCompanySize());
            append(sb, r.getTherapeuticAreas());
            append(sb, r.getKeyRegions());
            append(sb, r.getComments());
            append(sb, r.getRegOps());
            append(sb, r.getRegAffairs());
            append(sb, r.getItDigital());
            append(sb, r.getLateStage());
            append(sb, r.getFilingWindows());
            append(sb, r.getHealthAuthority());
            append(sb, r.getEctdVersion());
            append(sb, r.getModernizationGoals());
            append(sb, r.getExistingToolset());
            append(sb, r.getMa());
            append(sb, r.getLeanTeam());
            append(sb, r.getJobPostings());
            append(sb, r.getContactDesignation());
            append(sb, r.getContactName());
            append(sb, r.getEmail());
            append(sb, r.getPhone());
            append(sb, r.getLinkedIn());
            appendLast(sb, r.getCreatedAt() != null ? r.getCreatedAt().format(DT_FORMAT) : "");
            sb.append('\n');
        }

        return sb.toString().getBytes();
    }

    private static void append(StringBuilder sb, Object value) {
        sb.append(csv(value)).append(',');
    }

    private static void appendLast(StringBuilder sb, Object value) {
        sb.append(csv(value));
    }

    private static String csv(Object value) {
        if (value == null) return "";
        String s = String.valueOf(value);
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
