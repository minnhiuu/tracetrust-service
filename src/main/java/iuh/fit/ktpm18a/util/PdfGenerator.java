package iuh.fit.ktpm18a.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

@Component
@Slf4j
public class PdfGenerator {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String removeAccents(String src) {
        if (src == null) {
            return "";
        }
        String nfdNormalizedString = Normalizer.normalize(src, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String result = pattern.matcher(nfdNormalizedString).replaceAll("");
        // Replace special Vietnamese characters NFD does not cover fully
        result = result.replace('đ', 'd')
                       .replace('Đ', 'D')
                       .replace('ơ', 'o')
                       .replace('Ơ', 'O')
                       .replace('ư', 'u')
                       .replace('Ư', 'U');
        // Replace any remaining non-ascii characters to avoid encoding crash in standard WinAnsi font
        return result.replaceAll("[^\\x00-\\x7F]", "");
    }

    private String getValue(String content, String prefix, String defaultValue) {
        int index = content.indexOf(prefix);
        if (index != -1) {
            int end = content.indexOf("\n", index);
            if (end != -1) {
                return content.substring(index + prefix.length(), end).trim();
            }
            return content.substring(index + prefix.length()).trim();
        }
        return defaultValue;
    }

    public byte[] generateInitialPdf(String title, String content, String signerName) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            
            // Parse content fields dynamically
            String batchId = getValue(content, "Ma Lo Hang: ", "N/A");
            String productName = getValue(content, "Ten San Pham: ", "Fresh Meat Batch");
            String originFarm = getValue(content, "Nguon Goc: ", "TraceTrust Farm Partner");
            String weight = getValue(content, "Khoi Luong Thuc Nhan: ", "N/A");
            String status = getValue(content, "Tinh Trang Cam Quan: ", "Standard Quality");
            String date = getValue(content, "Ngay Ban Giao: ", LocalDateTime.now().format(DATE_TIME_FORMATTER));

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Draw Outer Page Border
                contentStream.setLineWidth(1f);
                contentStream.addRect(40, 40, 515, 762);
                contentStream.stroke();

                // Header Block
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                contentStream.newLineAtOffset(60, 770);
                contentStream.showText("TRACETRUST FOOD TRACEABILITY SYSTEM");
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 8);
                contentStream.newLineAtOffset(60, 755);
                contentStream.showText("Blockchain Logistics Network - Fresh Meat Verification");
                contentStream.endText();

                // Document Title
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                contentStream.newLineAtOffset(180, 710);
                contentStream.showText("DELIVERY NOTE & RECEIPT");
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                contentStream.newLineAtOffset(220, 690);
                contentStream.showText("(BIEN BAN GIAO NHAN HANG HOA)");
                contentStream.endText();

                // Draw Horizontal Separator
                contentStream.setLineWidth(1f);
                contentStream.moveTo(60, 670);
                contentStream.lineTo(535, 670);
                contentStream.stroke();

                // Sender & Receiver details
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                contentStream.newLineAtOffset(60, 640);
                contentStream.showText("BÊN GIAO (Farm Sender): ");
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                contentStream.showText(removeAccents(originFarm));
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                contentStream.newLineAtOffset(60, 620);
                contentStream.showText("BÊN NHẬN (Slaughterhouse): ");
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                contentStream.showText(removeAccents(signerName));
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                contentStream.newLineAtOffset(60, 600);
                contentStream.showText("NGÀY GIAO (Date): ");
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                contentStream.showText(removeAccents(date));
                contentStream.endText();

                // Table section
                int tableY = 480;
                int rowHeight = 25;

                // Draw Table Headers
                contentStream.setLineWidth(1f);
                contentStream.moveTo(60, tableY + rowHeight);
                contentStream.lineTo(535, tableY + rowHeight);
                contentStream.stroke();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 9);
                contentStream.newLineAtOffset(70, tableY + 8);
                contentStream.showText("Batch ID");
                contentStream.newLineAtOffset(100, 0);
                contentStream.showText("Product Description");
                contentStream.newLineAtOffset(210, 0);
                contentStream.showText("Weight (KG)");
                contentStream.newLineAtOffset(90, 0);
                contentStream.showText("Check Status");
                contentStream.endText();

                contentStream.moveTo(60, tableY);
                contentStream.lineTo(535, tableY);
                contentStream.stroke();

                // Draw Table Row 1
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                contentStream.newLineAtOffset(70, tableY - 18);
                contentStream.showText(removeAccents(batchId));
                
                contentStream.newLineAtOffset(100, 0);
                String safeProductName = removeAccents(productName);
                if (safeProductName.length() > 38) {
                    safeProductName = safeProductName.substring(0, 35) + "...";
                }
                contentStream.showText(safeProductName);
                
                contentStream.newLineAtOffset(210, 0);
                contentStream.showText(removeAccents(weight));
                
                contentStream.newLineAtOffset(90, 0);
                contentStream.showText(removeAccents(status));
                contentStream.endText();

                contentStream.moveTo(60, tableY - rowHeight);
                contentStream.lineTo(535, tableY - rowHeight);
                contentStream.stroke();

                // Table vertical borders
                contentStream.moveTo(60, tableY + rowHeight);
                contentStream.lineTo(60, tableY - rowHeight);
                contentStream.stroke();

                contentStream.moveTo(160, tableY + rowHeight);
                contentStream.lineTo(160, tableY - rowHeight);
                contentStream.stroke();

                contentStream.moveTo(370, tableY + rowHeight);
                contentStream.lineTo(370, tableY - rowHeight);
                contentStream.stroke();

                contentStream.moveTo(450, tableY + rowHeight);
                contentStream.lineTo(450, tableY - rowHeight);
                contentStream.stroke();

                contentStream.moveTo(535, tableY + rowHeight);
                contentStream.lineTo(535, tableY - rowHeight);
                contentStream.stroke();

                // Signatures section at bottom
                int sigY = 280;
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                contentStream.newLineAtOffset(110, sigY);
                contentStream.showText("ĐẠI DIỆN BÊN GIAO");
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 8);
                contentStream.newLineAtOffset(-10, -15);
                contentStream.showText("(Farm Representative - Signed)");
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
                contentStream.newLineAtOffset(380, sigY);
                contentStream.showText("ĐẠI DIỆN BÊN NHẬN");
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 8);
                contentStream.newLineAtOffset(-20, -15);
                contentStream.showText("(Slaughterhouse Receiver - Signed)");
                contentStream.endText();

                // Write signer names below signature space
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 9);
                contentStream.newLineAtOffset(110, sigY - 90);
                contentStream.showText(removeAccents(originFarm));
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 9);
                contentStream.newLineAtOffset(380, sigY - 90);
                contentStream.showText(removeAccents(signerName));
                contentStream.endText();
            }
            
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Failed to generate initial PDF: {}", e.getMessage());
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    public byte[] appendSignatureInfo(byte[] originalPdf, String transactionId, String hash, String signature, String certificate, LocalDateTime signedTime) {
        try (PDDocument document = Loader.loadPDF(originalPdf)) {
            // Draw visual digital stamp on the bottom right (inside the receiver's signature block on Page 1)
            PDPage page = document.getPage(0);
            
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                // Position of e-Signature stamp box right under the receiver signature line
                int stampX = 330;
                int stampY = 110;
                int stampW = 205;
                int stampH = 75;

                // Draw stamp background box (light grey highlight)
                contentStream.setLineWidth(1.5f);
                contentStream.addRect(stampX, stampY, stampW, stampH);
                contentStream.stroke();

                // Inner stamp border
                contentStream.setLineWidth(0.5f);
                contentStream.addRect(stampX + 2, stampY + 2, stampW - 4, stampH - 4);
                contentStream.stroke();

                // Write stamp details
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 8);
                contentStream.newLineAtOffset(stampX + 10, stampY + 60);
                contentStream.showText("[VERIFIED DIGITAL SIGNATURE]");
                
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 6);
                contentStream.newLineAtOffset(0, -14);
                contentStream.showText("SmartCA ID: " + (transactionId.length() > 25 ? transactionId.substring(0, 25) + "..." : transactionId));
                
                contentStream.newLineAtOffset(0, -10);
                contentStream.showText("SHA-256: " + (hash.length() > 25 ? hash.substring(0, 25) + "..." : hash));
                
                contentStream.newLineAtOffset(0, -10);
                contentStream.showText("Signed: " + signedTime.format(DATE_TIME_FORMATTER));
                
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 6);
                contentStream.newLineAtOffset(0, -10);
                contentStream.showText("TRACETRUST BLOCKCHAIN SECURED");
                contentStream.endText();
            }
            
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Failed to append signature to PDF: {}", e.getMessage());
            throw new RuntimeException("Failed to append signature to PDF", e);
        }
    }
}
