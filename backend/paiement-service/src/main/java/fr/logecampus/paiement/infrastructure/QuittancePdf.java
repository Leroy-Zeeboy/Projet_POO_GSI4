package fr.logecampus.paiement.infrastructure;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import fr.logecampus.paiement.infrastructure.persistance.QuittanceRepository.Quittance;

/** Quittance PDF (PDFBox), générée à la demande. Aucun numéro de téléphone. */
@Component
public class QuittancePdf {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generer(Quittance q, ZoneId fuseau) {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            PDType1Font gras = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            List<String> lignes = List.of(
                    "Numero : " + q.numero(),
                    "Type : " + q.type(),
                    "Montant : " + q.montantFcfa() + " FCFA",
                    "Reference operateur : " + q.referenceOperateur(),
                    "Emise le : " + FORMAT.format(q.emiseLe().atZone(fuseau)) + " (" + fuseau + ")",
                    q.moisCouverts().isEmpty() ? "" : "Mois couverts : "
                            + q.moisCouverts().stream().map(Object::toString).collect(Collectors.joining(", ")));
            try (PDPageContentStream flux = new PDPageContentStream(doc, page)) {
                flux.beginText();
                flux.setFont(gras, 18);
                flux.newLineAtOffset(60, 720);
                flux.showText("LogeCampus - Quittance");
                flux.setFont(normal, 12);
                for (String ligne : lignes) {
                    flux.newLineAtOffset(0, -24);
                    flux.showText(ligne);
                }
                flux.endText();
            }
            doc.save(sortie);
            return sortie.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
