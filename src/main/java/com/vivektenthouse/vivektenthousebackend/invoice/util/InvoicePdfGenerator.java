package com.vivektenthouse.vivektenthousebackend.invoice.util;

import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceItemResponse;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceResponse;
import com.vivektenthouse.vivektenthousebackend.invoice.exception.InvoicePdfGenerationException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class InvoicePdfGenerator {

    private static final String BUSINESS_NAME = "Vivek Tent House";
    private static final String BUSINESS_EMAIL = "tenthouse321@gmail.com";
    private static final String BUSINESS_PHONE = "7677902122 / 7050254070";
    private static final String BUSINESS_ADDRESS =
            "Chengauna, Post Narkatiyaganj, West Champaran, Bihar - 845455";

    private static final float PAGE_WIDTH = PDRectangle.A4.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();
    private static final float MARGIN = 40f;
    private static final float CONTENT_RIGHT = PAGE_WIDTH - MARGIN;
    private static final float BOTTOM_MARGIN = 50f;

    private static final float DESCRIPTION_X = MARGIN;
    private static final float DESCRIPTION_WIDTH = 250f;
    private static final float QUANTITY_RIGHT = 345f;
    private static final float UNIT_PRICE_RIGHT = 455f;
    private static final float LINE_TOTAL_RIGHT = CONTENT_RIGHT;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    public byte[] generate(InvoiceResponse invoice) {
        try (PDDocument document = new PDDocument()) {
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            Canvas canvas = new Canvas(document, regular, bold);
            drawHeader(canvas, invoice, regular, bold);
            drawCustomerAndBooking(canvas, invoice, regular, bold);
            drawItemsTable(canvas, invoice, regular, bold);
            drawTotals(canvas, invoice, regular, bold);
            drawNotes(canvas, invoice, regular, bold);
            drawFooter(canvas, regular);
            canvas.close();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new InvoicePdfGenerationException("Unable to generate invoice PDF", exception);
        }
    }

    private void drawHeader(Canvas canvas, InvoiceResponse invoice, PDType1Font regular, PDType1Font bold)
            throws IOException {
        float y = PAGE_HEIGHT - MARGIN;

        text(canvas, bold, 20, MARGIN, y, BUSINESS_NAME);
        textRight(canvas, bold, 22, CONTENT_RIGHT, y, "INVOICE");

        y -= 16;
        text(canvas, regular, 9, MARGIN, y, BUSINESS_ADDRESS);
        textRight(canvas, bold, 10, CONTENT_RIGHT, y, "Invoice No: " + nullSafe(invoice.getInvoiceNumber()));

        y -= 12;
        text(canvas, regular, 9, MARGIN, y,
                "Email: " + BUSINESS_EMAIL + "   Phone: " + BUSINESS_PHONE);
        textRight(canvas, regular, 9, CONTENT_RIGHT, y,
                "Invoice Date: " + formatDate(invoice.getInvoiceDate()));

        y -= 12;
        textRight(canvas, regular, 9, CONTENT_RIGHT, y,
                "Due Date: " + formatDate(invoice.getDueDate()));
        y -= 12;
        textRight(canvas, bold, 9, CONTENT_RIGHT, y,
                "Status: " + (invoice.getStatus() == null ? "" : invoice.getStatus().name()));

        y -= 20;
        line(canvas, MARGIN, y, CONTENT_RIGHT, y);
        canvas.setY(y);
    }

    private void drawCustomerAndBooking(Canvas canvas, InvoiceResponse invoice, PDType1Font regular,
                                        PDType1Font bold) throws IOException {
        float y = canvas.getY() - 22;

        text(canvas, bold, 10, MARGIN, y, "BILL TO");
        text(canvas, bold, 10, 330f, y, "BOOKING DETAILS");

        y -= 15;
        text(canvas, bold, 9, MARGIN, y, nullSafe(invoice.getCustomerName()));
        text(canvas, regular, 9, 330f, y, "Booking No: " + nullSafe(invoice.getBookingNumber()));

        y -= 12;
        text(canvas, regular, 9, MARGIN, y, "Phone: " + nullSafe(invoice.getCustomerPhone()));
        text(canvas, regular, 9, 330f, y, "Event: " + nullSafe(invoice.getEventType()));

        y -= 12;
        text(canvas, regular, 9, MARGIN, y, "Email: " + nullSafe(invoice.getCustomerEmail()));
        text(canvas, regular, 9, 330f, y, "Event Date: " + formatDate(invoice.getEventDate()));

        y -= 12;
        text(canvas, regular, 9, MARGIN, y, "Address: " + nullSafe(invoice.getCustomerAddress()));
        text(canvas, regular, 9, 330f, y, "Location: " + nullSafe(invoice.getEventLocation()));

        y -= 22;
        line(canvas, MARGIN, y, CONTENT_RIGHT, y);
        canvas.setY(y);
    }

    private void drawItemsTable(Canvas canvas, InvoiceResponse invoice, PDType1Font regular, PDType1Font bold)
            throws IOException {
        float y = canvas.getY() - 18;
        drawTableHeader(canvas, y, regular, bold);
        y -= 16;
        canvas.setY(y);

        List<InvoiceItemResponse> items = invoice.getItems() == null ? List.of() : invoice.getItems();
        for (InvoiceItemResponse item : items) {
            List<String> descriptionLines = wrap(
                    nullSafe(item.getDescription()),
                    regular,
                    9,
                    DESCRIPTION_WIDTH
            );
            if (descriptionLines.isEmpty()) {
                descriptionLines = List.of("");
            }

            float rowHeight = Math.max(18f, 12f * descriptionLines.size() + 6f);
            if (canvas.getY() - rowHeight < BOTTOM_MARGIN + 120f) {
                canvas.newPage();
                drawContinuationHeader(canvas, invoice, regular, bold);
                drawTableHeader(canvas, canvas.getY() - 18, regular, bold);
                canvas.setY(canvas.getY() - 34);
            }

            float rowTop = canvas.getY();
            float textY = rowTop;
            for (String descriptionLine : descriptionLines) {
                text(canvas, regular, 9, DESCRIPTION_X, textY, descriptionLine);
                textY -= 12;
            }

            textRight(canvas, regular, 9, QUANTITY_RIGHT, rowTop,
                    item.getQuantity() == null ? "0" : item.getQuantity().toString());
            textRight(canvas, regular, 9, UNIT_PRICE_RIGHT, rowTop, formatMoney(item.getUnitPrice()));
            textRight(canvas, regular, 9, LINE_TOTAL_RIGHT, rowTop, formatMoney(item.getLineTotal()));

            float nextY = rowTop - rowHeight;
            line(canvas, MARGIN, nextY + 4, CONTENT_RIGHT, nextY + 4);
            canvas.setY(nextY);
        }
    }

    private void drawContinuationHeader(Canvas canvas, InvoiceResponse invoice, PDType1Font regular,
                                        PDType1Font bold) throws IOException {
        float y = canvas.getY();
        text(canvas, bold, 13, MARGIN, y, BUSINESS_NAME);
        textRight(canvas, regular, 9, CONTENT_RIGHT, y,
                "Invoice No: " + nullSafe(invoice.getInvoiceNumber()) + " (continued)");
        canvas.setY(y - 8);
    }

    private void drawTableHeader(Canvas canvas, float y, PDType1Font regular, PDType1Font bold)
            throws IOException {
        line(canvas, MARGIN, y + 6, CONTENT_RIGHT, y + 6);
        text(canvas, bold, 9, DESCRIPTION_X, y, "Description");
        textRight(canvas, bold, 9, QUANTITY_RIGHT, y, "Qty");
        textRight(canvas, bold, 9, UNIT_PRICE_RIGHT, y, "Unit Price");
        textRight(canvas, bold, 9, LINE_TOTAL_RIGHT, y, "Line Total");
        line(canvas, MARGIN, y - 6, CONTENT_RIGHT, y - 6);
    }

    private void drawTotals(Canvas canvas, InvoiceResponse invoice, PDType1Font regular, PDType1Font bold)
            throws IOException {
        float requiredHeight = 130f;
        if (canvas.getY() - requiredHeight < BOTTOM_MARGIN) {
            canvas.newPage();
            drawContinuationHeader(canvas, invoice, regular, bold);
        }

        float y = canvas.getY() - 20;
        float labelX = 360f;

        textRight(canvas, regular, 9, labelX, y, "Subtotal:");
        textRight(canvas, regular, 9, LINE_TOTAL_RIGHT, y, formatMoney(invoice.getSubtotal()));
        y -= 14;

        if (isPositive(invoice.getDiscountAmount())) {
            textRight(canvas, regular, 9, labelX, y, "Discount:");
            textRight(canvas, regular, 9, LINE_TOTAL_RIGHT, y,
                    "-" + formatMoney(invoice.getDiscountAmount()));
            y -= 14;
        }

        if (isPositive(invoice.getTaxAmount())) {
            textRight(canvas, regular, 9, labelX, y, "Tax:");
            textRight(canvas, regular, 9, LINE_TOTAL_RIGHT, y, formatMoney(invoice.getTaxAmount()));
            y -= 14;
        }

        line(canvas, labelX, y + 4, CONTENT_RIGHT, y + 4);
        textRight(canvas, bold, 10, labelX, y, "Total Amount:");
        textRight(canvas, bold, 10, LINE_TOTAL_RIGHT, y, formatMoney(invoice.getTotalAmount()));
        y -= 16;

        textRight(canvas, regular, 9, labelX, y, "Amount Paid:");
        textRight(canvas, regular, 9, LINE_TOTAL_RIGHT, y, formatMoney(invoice.getAmountPaid()));
        y -= 14;

        textRight(canvas, bold, 10, labelX, y, "Balance Due:");
        textRight(canvas, bold, 10, LINE_TOTAL_RIGHT, y, formatMoney(invoice.getBalanceDue()));

        canvas.setY(y - 18);
    }

    private void drawNotes(Canvas canvas, InvoiceResponse invoice, PDType1Font regular, PDType1Font bold)
            throws IOException {
        String notes = nullSafe(invoice.getNotes());
        if (notes.isBlank()) {
            return;
        }

        List<String> noteLines = wrap(notes, regular, 9, CONTENT_RIGHT - MARGIN);
        float requiredHeight = 26f + (noteLines.size() * 12f);
        if (canvas.getY() - requiredHeight < BOTTOM_MARGIN) {
            canvas.newPage();
            drawContinuationHeader(canvas, invoice, regular, bold);
        }

        float y = canvas.getY() - 8;
        text(canvas, bold, 9, MARGIN, y, "Notes");
        y -= 14;
        for (String noteLine : noteLines) {
            text(canvas, regular, 9, MARGIN, y, noteLine);
            y -= 12;
        }
        canvas.setY(y);
    }

    private void drawFooter(Canvas canvas, PDType1Font regular) throws IOException {
        float y = Math.max(canvas.getY() - 24, BOTTOM_MARGIN);
        line(canvas, MARGIN, y + 10, CONTENT_RIGHT, y + 10);
        text(canvas, regular, 8, MARGIN, y,
                "This is a computer-generated invoice. Thank you for choosing " + BUSINESS_NAME + ".");
    }

    private void line(Canvas canvas, float startX, float startY, float endX, float endY) throws IOException {
        canvas.getStream().setLineWidth(0.5f);
        canvas.getStream().moveTo(startX, startY);
        canvas.getStream().lineTo(endX, endY);
        canvas.getStream().stroke();
    }

    private void text(Canvas canvas, PDType1Font font, float fontSize, float x, float y, String value)
            throws IOException {
        String safeValue = sanitize(value);
        if (safeValue.isEmpty()) {
            return;
        }
        canvas.getStream().beginText();
        canvas.getStream().setFont(font, fontSize);
        canvas.getStream().newLineAtOffset(x, y);
        canvas.getStream().showText(safeValue);
        canvas.getStream().endText();
    }

    private void textRight(Canvas canvas, PDType1Font font, float fontSize, float right, float y, String value)
            throws IOException {
        String safeValue = sanitize(value);
        if (safeValue.isEmpty()) {
            return;
        }
        float textWidth = font.getStringWidth(safeValue) / 1000f * fontSize;
        text(canvas, font, fontSize, right - textWidth, y, safeValue);
    }

    private List<String> wrap(String value, PDType1Font font, float fontSize, float maxWidth)
            throws IOException {
        List<String> lines = new ArrayList<>();
        String safeValue = sanitize(value);
        if (safeValue.isBlank()) {
            return lines;
        }

        String[] words = safeValue.split("\\s+");
        StringBuilder currentLine = new StringBuilder();
        for (String word : words) {
            String candidate = currentLine.isEmpty() ? word : currentLine + " " + word;
            float candidateWidth = font.getStringWidth(sanitize(candidate)) / 1000f * fontSize;
            if (candidateWidth > maxWidth && !currentLine.isEmpty()) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder(word);
            } else {
                currentLine = new StringBuilder(candidate);
            }
        }
        if (!currentLine.isEmpty()) {
            lines.add(currentLine.toString());
        }
        return lines;
    }

    private String formatMoney(BigDecimal amount) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        value = value.setScale(2, RoundingMode.HALF_UP);
        return String.format(Locale.ENGLISH, "Rs. %,.2f", value);
    }

    private boolean isPositive(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    private String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE_FORMATTER);
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private String sanitize(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value
                .replace("\u20B9", "Rs.")
                .replace("\r", " ")
                .replace("\n", " ");

        StringBuilder builder = new StringBuilder(normalized.length());
        for (char character : normalized.toCharArray()) {
            if (character == '\t') {
                builder.append(' ');
            } else if (character >= 32 && character <= 255) {
                builder.append(character);
            } else {
                builder.append('?');
            }
        }
        return builder.toString().trim();
    }

    private static final class Canvas {

        private final PDDocument document;
        private final PDType1Font regular;
        private final PDType1Font bold;
        private PDPageContentStream stream;
        private float y;

        private Canvas(PDDocument document, PDType1Font regular, PDType1Font bold) throws IOException {
            this.document = document;
            this.regular = regular;
            this.bold = bold;
            openNewPage();
        }

        private void newPage() throws IOException {
            if (stream != null) {
                stream.close();
            }
            openNewPage();
        }

        private void openNewPage() throws IOException {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            stream = new PDPageContentStream(document, page);
            y = PAGE_HEIGHT - MARGIN;
        }

        private PDPageContentStream getStream() {
            return stream;
        }

        private float getY() {
            return y;
        }

        private void setY(float y) {
            this.y = y;
        }

        private void close() throws IOException {
            if (stream != null) {
                stream.close();
            }
        }
    }
}
