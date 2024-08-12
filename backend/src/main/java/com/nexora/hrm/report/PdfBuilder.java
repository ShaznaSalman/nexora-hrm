package com.nexora.hrm.report;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

/** Small helper for the printable documents (invoices, payslips, reports). */
public final class PdfBuilder {
    private static final Color ACCENT = new Color(13, 148, 136);
    private static final Font BRAND = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, ACCENT);
    private static final Font TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
    private static final Font HEAD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
    private static final Font BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font BODY = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font MUTED = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final Document doc = new Document(PageSize.A4, 48, 48, 48, 48);

    public PdfBuilder(String title, String subtitle) {
        PdfWriter.getInstance(doc, out);
        doc.open();
        add(new Paragraph("NEXORA HRM", BRAND));
        Paragraph t = new Paragraph(title, TITLE);
        t.setSpacingBefore(6);
        add(t);
        if (subtitle != null) add(new Paragraph(subtitle, MUTED));
        spacer();
    }

    public PdfBuilder heading(String text) {
        Paragraph p = new Paragraph(text, BOLD);
        p.setSpacingBefore(10);
        p.setSpacingAfter(4);
        return add(p);
    }

    public PdfBuilder keyValues(Map<String, String> rows) {
        PdfPTable t = new PdfPTable(new float[]{1, 2});
        t.setWidthPercentage(100);
        rows.forEach((k, v) -> {
            t.addCell(cell(k, MUTED, null, Element.ALIGN_LEFT));
            t.addCell(cell(v == null || v.isBlank() ? "-" : v, BODY, null, Element.ALIGN_LEFT));
        });
        return add(t);
    }

