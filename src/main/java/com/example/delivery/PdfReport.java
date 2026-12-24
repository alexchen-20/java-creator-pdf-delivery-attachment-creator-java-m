package com.example.delivery;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public record PdfReport(String creatorId, String title, byte[] bytes) {
    public static PdfReport create(String creatorId, String title, int deliveredCount) {
        String body = "Creator report: " + title + "\\nDelivered subscribers: " + deliveredCount;
        String pdf = "%PDF-1.4\\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\\n"
                + "2 0 obj<</Type/Pages/Count 0/Kids[]>>endobj\\n"
                + "% " + body + "\\n%%EOF";
        return new PdfReport(creatorId, title, pdf.getBytes(StandardCharsets.UTF_8));
    }

    public String dataUrl() {
        return "data:application/pdf;base64," + Base64.getEncoder().encodeToString(bytes);
    }
}
