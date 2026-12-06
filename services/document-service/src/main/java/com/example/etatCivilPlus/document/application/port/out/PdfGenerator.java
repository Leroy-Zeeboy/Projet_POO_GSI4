package com.example.etatCivilPlus.document.application.port.out;

public interface PdfGenerator {
    byte[] generate(String type, String numero, String citoyenId, String date, byte[] qrImage);
}
