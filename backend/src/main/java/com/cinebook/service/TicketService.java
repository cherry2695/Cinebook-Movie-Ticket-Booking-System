package com.cinebook.service;

import com.cinebook.entity.Booking;
import com.cinebook.entity.BookingFoodItem;
import com.cinebook.entity.BookingSeat;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    public String buildQrPayload(Booking booking) {
        // Contains only secure opaque verification token and booking reference (no PII)
        return "CINEBOOK|REF:" + booking.getBookingReference() + "|TOKEN:" + booking.getQrToken();
    }

    public byte[] generateQrCodePng(Booking booking, int size) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = Map.of(
                    EncodeHintType.MARGIN, 1,
                    EncodeHintType.CHARACTER_SET, "UTF-8"
            );
            BitMatrix matrix = writer.encode(buildQrPayload(booking), BarcodeFormat.QR_CODE, size, size, hints);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Failed to generate ticket QR code", e);
        }
    }

    public String generateQrCodeBase64(Booking booking) {
        byte[] png = generateQrCodePng(booking, 240);
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(png);
    }

    public byte[] generateTicketPdf(Booking booking) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Color darkBg = new Color(15, 23, 42);
            Color crimson = new Color(229, 9, 20);
            Color mutedGrey = new Color(100, 116, 139);
            Color lightSurface = new Color(248, 250, 252);

            Font brandFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Color.WHITE);
            Font tagFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(226, 232, 240));
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, darkBg);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, mutedGrey);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, darkBg);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 10, darkBg);
            Font statusFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, crimson);

            // Header Banner
            PdfPTable header = new PdfPTable(2);
            header.setWidthPercentage(100);
            header.setWidths(new float[]{65, 35});

            PdfPCell brandCell = new PdfPCell();
            brandCell.setBackgroundColor(darkBg);
            brandCell.setPadding(16);
            brandCell.setBorder(Rectangle.NO_BORDER);
            brandCell.addElement(new Paragraph("CINEBOOK", brandFont));
            brandCell.addElement(new Paragraph("Official Digital E-Ticket", tagFont));
            header.addCell(brandCell);

            PdfPCell refCell = new PdfPCell();
            refCell.setBackgroundColor(crimson);
            refCell.setPadding(16);
            refCell.setBorder(Rectangle.NO_BORDER);
            refCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph refP = new Paragraph("BOOKING REF\n" + booking.getBookingReference(),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE));
            refP.setAlignment(Element.ALIGN_RIGHT);
            refCell.addElement(refP);
            header.addCell(refCell);

            document.add(header);
            document.add(Chunk.NEWLINE);

            // Movie & QR Section
            PdfPTable mainTable = new PdfPTable(2);
            mainTable.setWidthPercentage(100);
            mainTable.setWidths(new float[]{65, 35});

            PdfPCell infoCell = new PdfPCell();
            infoCell.setPadding(14);
            infoCell.setBackgroundColor(lightSurface);
            infoCell.setBorderColor(new Color(226, 232, 240));

            infoCell.addElement(new Paragraph(booking.getShow().getMovie().getTitle(), titleFont));
            infoCell.addElement(new Paragraph(
                    booking.getShow().getLanguage() + " | " + booking.getShow().getFormat().getLabel()
                            + " | " + booking.getShow().getMovie().getCertification(),
                    regularFont));
            infoCell.addElement(new Paragraph(" "));

            infoCell.addElement(new Paragraph("THEATRE & SCREEN", labelFont));
            infoCell.addElement(new Paragraph(
                    booking.getShow().getTheatre().getName() + " (" + booking.getShow().getTheatre().getCity().getName() + ")",
                    valueFont));
            infoCell.addElement(new Paragraph(booking.getShow().getScreen().getName() + " - " + booking.getShow().getTheatre().getAddress(), regularFont));
            infoCell.addElement(new Paragraph(" "));

            infoCell.addElement(new Paragraph("SHOW DATE & TIME", labelFont));
            infoCell.addElement(new Paragraph(
                    booking.getShow().getShowDate().format(DATE_FMT) + " at " + booking.getShow().getStartTime().format(TIME_FMT),
                    valueFont));
            infoCell.addElement(new Paragraph(" "));

            String seatsText = booking.getSeats().stream()
                    .map(BookingSeat::getSeatCode)
                    .collect(Collectors.joining(", "));
            infoCell.addElement(new Paragraph("SEATS (" + booking.getSeats().size() + ")", labelFont));
            infoCell.addElement(new Paragraph(seatsText, valueFont));
            infoCell.addElement(new Paragraph(" "));

            infoCell.addElement(new Paragraph("STATUS", labelFont));
            infoCell.addElement(new Paragraph(booking.getStatus().name(), statusFont));
            mainTable.addCell(infoCell);

            PdfPCell qrCell = new PdfPCell();
            qrCell.setPadding(14);
            qrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            qrCell.setBorderColor(new Color(226, 232, 240));

            Image qrImage = Image.getInstance(generateQrCodePng(booking, 180));
            qrImage.scaleAbsolute(150, 150);
            qrImage.setAlignment(Element.ALIGN_CENTER);
            qrCell.addElement(qrImage);

            Paragraph scanNote = new Paragraph("Scan at Cinema Entry", labelFont);
            scanNote.setAlignment(Element.ALIGN_CENTER);
            qrCell.addElement(scanNote);
            mainTable.addCell(qrCell);

            document.add(mainTable);
            document.add(Chunk.NEWLINE);

            // Food items if any
            if (booking.getFoodItems() != null && !booking.getFoodItems().isEmpty()) {
                Paragraph foodHdr = new Paragraph("FOOD & BEVERAGES", labelFont);
                document.add(foodHdr);
                for (BookingFoodItem f : booking.getFoodItems()) {
                    document.add(new Paragraph(
                            f.getQuantity() + "x " + f.getItemName() + " — Rs. " + f.getTotalPrice(),
                            regularFont
                    ));
                }
                document.add(Chunk.NEWLINE);
            }

            // Payment Breakdown
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(100);
            summary.setWidths(new float[]{70, 30});
            addSummaryRow(summary, "Ticket Subtotal", "Rs. " + booking.getTicketSubtotal(), regularFont);
            addSummaryRow(summary, "Food & Beverages", "Rs. " + booking.getFoodSubtotal(), regularFont);
            addSummaryRow(summary, "Convenience Fee", "Rs. " + booking.getConvenienceFee(), regularFont);
            addSummaryRow(summary, "Taxes (GST)", "Rs. " + booking.getTaxAmount(), regularFont);
            if (booking.getDiscountAmount().signum() > 0) {
                addSummaryRow(summary, "Discount (" + booking.getCouponCode() + ")", "- Rs. " + booking.getDiscountAmount(), regularFont);
            }
            addSummaryRow(summary, "Total Paid", "Rs. " + booking.getTotalAmount(), valueFont);

            document.add(summary);
            document.add(Chunk.NEWLINE);
            document.add(new Paragraph("Thank you for booking with CineBook. Please arrive 15 minutes prior to showtime.", labelFont));

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate ticket PDF", e);
        }
    }

    private void addSummaryRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, font));
        c1.setBorder(Rectangle.BOTTOM);
        c1.setBorderColor(new Color(226, 232, 240));
        c1.setPadding(6);
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(value, font));
        c2.setBorder(Rectangle.BOTTOM);
        c2.setBorderColor(new Color(226, 232, 240));
        c2.setPadding(6);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(c2);
    }
}
