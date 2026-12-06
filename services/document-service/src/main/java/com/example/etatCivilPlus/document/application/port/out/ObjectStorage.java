package com.example.etatCivilPlus.document.application.port.out;

public interface ObjectStorage {
    void store(String objectName, byte[] content, String contentType);
}
