package com.example.etatCivilPlus.document.infrastructure.adapter.out.pdfbox;

import com.example.etatCivilPlus.document.application.port.out.PdfGenerator;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;

@Component
public class PdfBoxDocumentGenerator implements PdfGenerator {
    @Override
    public byte[] generate(String type, String numero, String citoyenId, String date, byte[] qrImage) {
        try (PDDocument pdf = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            pdf.addPage(page);
            PDImageXObject image = PDImageXObject.createFromByteArray(pdf, qrImage, "verification-qr");
            try (PDPageContentStream content = new PDPageContentStream(pdf, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                content.newLineAtOffset(60, 760);
                content.showText(printable("ETAT CIVIL - " + type));
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(0, -40);
                content.showText(printable("Numero: " + numero));
                content.newLineAtOffset(0, -24);
                content.showText(printable("Citoyen: " + citoyenId));
                content.newLineAtOffset(0, -24);
                content.showText(printable("Date: " + date));
                content.endText();
                content.drawImage(image, 380, 520, 140, 140);
            }
            pdf.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not generate PDF document", exception);
        }
    }

    private String printable(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }
}
