package com.example.etatCivilPlus.document.application.port.out;

public interface QrCodeGenerator {
    byte[] generate(String payload);
}
