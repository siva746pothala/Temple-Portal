package com.temple.web.service;

import com.temple.web.entity.Receipt;
import org.openpdf.text.*;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Service
public class ReceiptPdfService {

    public byte[] generateReceiptPdf(Receipt receipt, String templeName, String templeAddress) {
        return generateReceiptPdf(receipt, templeName, templeAddress, null);
    }

    public byte[] generateReceiptPdf(Receipt receipt, String templeName, String templeAddress, String logoFilePath) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A5.rotate(), 28, 28, 24, 24);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Color maroon = new Color(74, 13, 16);
            Color gold = new Color(229, 169, 59);

            Font headerFont = new Font(Font.TIMES_ROMAN, 18, Font.BOLD, Color.WHITE);
            Font subHeaderFont = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(245, 230, 211));
            Font labelFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.DARK_GRAY);
            Font valFont = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);

            Image logo = null;
            if (logoFilePath != null && !logoFilePath.isBlank()) {
                try {
                    logo = Image.getInstance(logoFilePath);
                    logo.scaleToFit(48f, 48f);
                } catch (Exception e) {
                    System.err.println("Could not embed logo into PDF receipt (" + logoFilePath + "): " + e.getMessage());
                }
            }

            PdfPTable banner = (logo != null) ? new PdfPTable(new float[]{18f, 82f}) : new PdfPTable(1);
            banner.setWidthPercentage(100);

            if (logo != null) {
                PdfPCell logoCell = new PdfPCell(logo, false);
                logoCell.setBackgroundColor(maroon);
                logoCell.setBorderColor(gold);
                logoCell.setBorderWidth(0f);
                logoCell.setBorderWidthBottom(3f);
                logoCell.setPadding(8f);
                logoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                banner.addCell(logoCell);
            }

            PdfPCell headerCell = new PdfPCell();
            headerCell.setBackgroundColor(maroon);
            headerCell.setBorderColor(gold);
            headerCell.setBorderWidth(0f);
            headerCell.setBorderWidthBottom(3f);
            headerCell.setPadding(12f);
            headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            headerCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            Paragraph title = new Paragraph(templeName, headerFont);
            title.setAlignment(Element.ALIGN_CENTER);
            Paragraph addr = new Paragraph(templeAddress + " | OFFICIAL DEVOTEE RECEIPT", subHeaderFont);
            addr.setAlignment(Element.ALIGN_CENTER);
            headerCell.addElement(title);
            headerCell.addElement(addr);
            banner.addCell(headerCell);
            doc.add(banner);

            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{35f, 65f});

            addRow(table, "Receipt Number:", receipt.getReceiptNumber(), labelFont, valFont);
            addRow(table, "Category:", receipt.getCategory(), labelFont, valFont);
            addRow(table, "Seva / Purpose:", receipt.getReferenceItemName(), labelFont, valFont);
            addRow(table, "Devotee Name:", receipt.getDevoteeName(), labelFont, valFont);
            if (receipt.getGotra() != null && !receipt.getGotra().isBlank()) {
                addRow(table, "Gotra:", receipt.getGotra(), labelFont, valFont);
            }
            if (receipt.getScheduledDate() != null) {
                addRow(table, "Scheduled Date:", receipt.getScheduledDate().toString(), labelFont, valFont);
            }
            addRow(table, "Amount Paid:", "INR " + receipt.getAmountInr() + ".00 (" + receipt.getPaymentMode() + ")", labelFont, valFont);
            if (receipt.getPaymentRef() != null && !receipt.getPaymentRef().isBlank()) {
                addRow(table, "Reference / Mode:", receipt.getPaymentRef(), labelFont, valFont);
            }
            addRow(table, "Issued On:", receipt.getCreatedAt().toLocalDate().toString(), labelFont, valFont);

            doc.add(table);

            doc.add(new Paragraph(" "));
            Paragraph footer = new Paragraph("May Lord Venkateswara bless you and your family. Official Temple Counter Receipt.",
                    new Font(Font.TIMES_ROMAN, 9, Font.ITALIC, Color.GRAY));
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate receipt PDF", e);
        }
    }

    private void addRow(PdfPTable table, String label, String value, Font labelFont, Font valFont) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, labelFont));
        c1.setPadding(6f);
        c1.setBackgroundColor(new Color(251, 247, 236));
        PdfPCell c2 = new PdfPCell(new Phrase(value, valFont));
        c2.setPadding(6f);
        table.addCell(c1);
        table.addCell(c2);
    }
}
