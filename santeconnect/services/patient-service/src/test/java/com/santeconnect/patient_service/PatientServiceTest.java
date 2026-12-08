package com.santeconnect.patient_service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    PatientRepository repository;

    @InjectMocks
    PatientService service;

    @Test
    void enregistrer_un_patient_le_sauvegarde_et_le_retourne() {
        Patient patient = Patient.builder()
                .nom("Simo").prenom("Stella")
                .dateNaissance(LocalDate.of(2000, 5, 10))
                .telephone("699000000").email("stella@example.com")
                .groupeSanguin("O+").allergies("Pénicilline")
                .build();
        when(repository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        Patient resultat = service.enregistrer(patient);

        assertThat(resultat.getNom()).isEqualTo("Simo");
        assertThat(resultat.getGroupeSanguin()).isEqualTo("O+");
        verify(repository).save(patient);
    }
}
