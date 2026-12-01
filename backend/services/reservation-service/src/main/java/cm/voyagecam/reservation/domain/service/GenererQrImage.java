package cm.voyagecam.reservation.domain.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;

public final class GenererQrImage {
    private GenererQrImage() {}

    public static byte[] enPng(String contenu, int taille) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(contenu, BarcodeFormat.QR_CODE, taille, taille);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erreur génération QR PNG", e);
        }
    }
}
