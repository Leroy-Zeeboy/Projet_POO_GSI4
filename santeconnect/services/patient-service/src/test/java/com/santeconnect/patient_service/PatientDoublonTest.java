package com.santeconnect.patient_service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientDoublonTest {

    @Mock
    PatientRepository repository;

    @InjectMocks
    PatientService service;

    @Test
    void enregistrer_un_doublon_leve_une_exception_et_ne_sauvegarde_pas() {
        LocalDate naissance = LocalDate.of(2000, 5, 10);
        Patient patient = Patient.builder()
                .nom("Simo").prenom("Stella").dateNaissance(naissance).build();
        when(repository.existsByNomAndPrenomAndDateNaissance("Simo", "Stella", naissance))
                .thenReturn(true);

        assertThatThrownBy(() -> service.enregistrer(patient))
                .isInstanceOf(PatientDejaExistantException.class);

        verify(repository, never()).save(any(Patient.class));
    }
}
