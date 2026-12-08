package com.santeconnect.patient_service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientConsentementTest {

    @Mock
    PatientRepository repository;

    @InjectMocks
    PatientService service;

    @Test
    void accorder_un_consentement_l_ajoute_au_patient_et_sauvegarde() {
        Patient patient = Patient.builder().id(1L).nom("Simo").prenom("Stella").build();
        when(repository.findById(1L)).thenReturn(Optional.of(patient));
        when(repository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        Patient resultat = service.accorderConsentement(1L, TypeConsentement.PARTAGE_DONNEES);

        assertThat(resultat.getConsentements()).containsExactly(TypeConsentement.PARTAGE_DONNEES);
        verify(repository).save(patient);
    }
}
