package com.santeconnect.patient_service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientIdentifiantTest {

    @Mock
    PatientRepository repository;

    @InjectMocks
    PatientService service;

    @Test
    void enregistrer_attribue_un_identifiant_de_sante_unique() {
        when(repository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        Patient p1 = service.enregistrer(Patient.builder().nom("Simo").prenom("Stella").build());
        Patient p2 = service.enregistrer(Patient.builder().nom("Mba").prenom("Paul").build());

        assertThat(p1.getIdentifiantSante()).matches("SC-[0-9A-F]{8}");
        assertThat(p2.getIdentifiantSante()).matches("SC-[0-9A-F]{8}");
        assertThat(p1.getIdentifiantSante()).isNotEqualTo(p2.getIdentifiantSante());
    }
}
