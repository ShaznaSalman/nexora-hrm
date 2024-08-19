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

    /** A table with a coloured header row; columns listed in rightAligned are right-aligned (numbers). */
    public PdfBuilder table(String[] headers, List<String[]> rows, float[] widths, int... rightAligned) {
        PdfPTable t = new PdfPTable(widths);
        t.setWidthPercentage(100);
        t.setSpacingBefore(4);
        for (int i = 0; i < headers.length; i++) t.addCell(cell(headers[i], HEAD, ACCENT, align(i, rightAligned)));
        for (String[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                PdfPCell c = cell(row[i] == null ? "" : row[i], BODY, null, align(i, rightAligned));
                c.setBorderWidthBottom(0.5f);
                c.setBorderColorBottom(Color.LIGHT_GRAY);
                t.addCell(c);
            }
        }
        if (rows.isEmpty()) {
            PdfPCell c = cell("No rows", MUTED, null, Element.ALIGN_LEFT);
            c.setColspan(headers.length);
            t.addCell(c);
        }
        return add(t);
    }

    public PdfBuilder total(String label, String value) {
        Paragraph p = new Paragraph(label + "   " + value, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13));
        p.setAlignment(Element.ALIGN_RIGHT);
        p.setSpacingBefore(10);
        return add(p);
    }

    public PdfBuilder note(String text) {
        Paragraph p = new Paragraph(text, MUTED);
        p.setSpacingBefore(18);
        return add(p);
    }

    public byte[] build() {
        doc.close();
        return out.toByteArray();
    }

    public static ResponseEntity<byte[]> response(byte[] pdf, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename.replaceAll("[^A-Za-z0-9._-]", "_") + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    public static String money(Double v) {
        return String.format("%,.2f", v == null ? 0 : v);
    }

    private PdfBuilder add(Element e) {
        try {
            doc.add(e);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not build PDF", ex);
        }
        return this;
    }

    private void spacer() {
        add(new Paragraph(" ", BODY));
    }

    private static int align(int column, int[] rightAligned) {
        for (int r : rightAligned) if (r == column) return Element.ALIGN_RIGHT;
        return Element.ALIGN_LEFT;
    }

    private static PdfPCell cell(String text, Font font, Color bg, int align) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(5);
        c.setHorizontalAlignment(align);
        if (bg != null) c.setBackgroundColor(bg);
        return c;
    }
}
