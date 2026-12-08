package com.santeconnect.patient_service;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.assertThat;

class CarteQrTest {

    private final CarteQrService service = new CarteQrService();

    @Test
    void genererQr_produit_une_image_qui_contient_l_identifiant_de_sante() throws Exception {
        Patient patient = Patient.builder().identifiantSante("SC-1A2B3C4D").build();

        byte[] png = service.genererQr(patient);

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        Result resultat = new MultiFormatReader().decode(bitmap);
        assertThat(resultat.getText()).isEqualTo("SC-1A2B3C4D");
    }
}
