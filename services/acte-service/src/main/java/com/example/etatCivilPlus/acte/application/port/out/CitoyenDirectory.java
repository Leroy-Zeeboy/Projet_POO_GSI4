package com.example.etatCivilPlus.acte.application.port.out;

public interface CitoyenDirectory {
    Contact findById(String citoyenId);

    record Contact(Long id, String nom, String prenoms, String email, String telephone) {}
}
