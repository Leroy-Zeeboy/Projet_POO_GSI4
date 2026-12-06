package com.example.etatCivilPlus.declaration.application.port.out;

public interface CitoyenDirectory {
    Contact findById(String citoyenId);

    record Contact(Long id, String nom, String prenoms, String email, String telephone,
                   String dateNaissance, String lieuNaissance) {}
}
