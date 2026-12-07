package fr.logecampus.bail.infrastructure.externe;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import fr.logecampus.bail.domaine.bail.Bail;
import fr.logecampus.bail.domaine.port.DocumentBail;
import fr.logecampus.commun.argent.MontantFcfa;

/** Bail en PDF (EF-33) : parties désignées par identifiant, aucun téléphone (RG-02). Dates en Africa/Douala. */
@Component
class DocumentBailPdf implements DocumentBail {

    private static final DateTimeFormatter HORODATAGE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.of("Africa/Douala"));
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public byte[] generer(Bail bail) {
        List<String> lignes = new ArrayList<>();
        lignes.add("Logement : " + valeur(bail.titreLogement()));
        lignes.add("Reference du logement : " + bail.logementId());
        lignes.add("Bailleur (compte LogeCampus) : " + bail.bailleurId());
        lignes.add("Etudiant locataire (compte LogeCampus) : " + bail.etudiantId());
        lignes.add("");
        lignes.add("Loyer mensuel : " + fcfa(bail.loyerMensuel()));
        lignes.add("Loyer annuel : " + fcfa(bail.loyerAnnuel()));
        lignes.add("Caution : " + fcfa(bail.caution()));
        lignes.add("Penalite de retard : " + fcfa(bail.penaliteRetard()));
        lignes.add("Date de debut : " + DATE.format(bail.dateDebut()));
        lignes.add("Duree : " + bail.dureeMois() + " mois");
        lignes.add("");
        lignes.add("Tous les paiements passent par LogeCampus (Mobile Money).");
        lignes.add("");
        lignes.add("Signature de l'etudiant : " + signature(bail.signeEtudiantLe()));
        lignes.add("Signature du bailleur : " + signature(bail.signeBailleurLe()));
        lignes.add("Statut : " + bail.etat().name());
        lignes.add("Reference du bail : " + bail.id());

        try (PDDocument document = new PDDocument(); ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDType1Font gras = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            try (PDPageContentStream flux = new PDPageContentStream(document, page)) {
                flux.beginText();
                flux.setFont(gras, 16);
                flux.newLineAtOffset(60, 780);
                flux.showText("Contrat de bail - LogeCampus");
                flux.setFont(normal, 11);
                flux.setLeading(17);
                flux.newLine();
                flux.newLine();
                for (String ligne : lignes) {
                    flux.showText(ligne);
                    flux.newLine();
                }
                flux.endText();
            }
            document.save(sortie);
            return sortie.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Génération du bail PDF impossible", e);
        }
    }

    private static String fcfa(MontantFcfa montant) {
        // Espaces simples : la police standard WinAnsi n'a pas l'espace insécable fine.
        return String.format("%,d", montant.valeur()).replace(',', ' ').replace(' ', ' ').replace(' ', ' ')
                + " FCFA";
    }

    private static String signature(Instant horodatage) {
        return horodatage == null ? "en attente" : "signe par code OTP le " + HORODATAGE.format(horodatage);
    }

    private static String valeur(String texte) {
        return texte == null ? "-" : texte.replaceAll("[^\\x20-\\x7E\\u00A0-\\u00FF]", "?");
    }
}
