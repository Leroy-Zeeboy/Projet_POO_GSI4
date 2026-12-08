package com.santeconnect.patient_service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class CarteQrService {

    private static final int TAILLE = 300;

    public byte[] genererQr(Patient patient) {
        try {
            BitMatrix matrice = new QRCodeWriter()
                    .encode(patient.getIdentifiantSante(), BarcodeFormat.QR_CODE, TAILLE, TAILLE);
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrice, "PNG", sortie);
            return sortie.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Impossible de générer le QR code", e);
        }
    }
}
