package com.service.elobo.Service;

import com.service.elobo.Modele.Consultation;
import com.service.elobo.Modele.StatutConsultation;
import com.service.elobo.Repository.ConsultationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;

    @InjectMocks
    private ConsultationService consultationService;

    @Test
    void doit_planifier_et_sauvegarder_une_consultation() {
        // Given
        UUID patientId = UUID.randomUUID();
        UUID medecinId = UUID.randomUUID();
        LocalDateTime dateFuture = LocalDateTime.now().plusDays(1);
        String motif = "Consultation générale";

        // On simule le comportement du repository lors du save()
        when(consultationRepository.save(any(Consultation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Consultation resultat = consultationService.planifier(patientId, medecinId, dateFuture, motif);

        // Then
        assertThat(resultat).isNotNull();
        assertThat(resultat.getStatut()).isEqualTo(StatutConsultation.PLANIFIEE);
        assertThat(resultat.getMotif()).isEqualTo(motif);
        verify(consultationRepository, times(1)).save(any(Consultation.class));
    }

    @Test
    void doit_retourner_une_consultation_existante_par_son_id() {
        // Given
        Consultation existante = Consultation.creer(
                UUID.randomUUID(), UUID.randomUUID(), LocalDateTime.now().plusDays(2), "Bilan"
        );
        when(consultationRepository.findById(existante.getId())).thenReturn(Optional.of(existante));

        // When
        Consultation resultat = consultationService.obtenirParId(existante.getId());

        // Then
        assertThat(resultat.getId()).isEqualTo(existante.getId());
        assertThat(resultat.getMotif()).isEqualTo("Bilan");
    }

    @Test
    void doit_lever_une_exception_si_consultation_introuvable() {
        UUID idInconnu = UUID.randomUUID();
        when(consultationRepository.findById(idInconnu)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> consultationService.obtenirParId(idInconnu))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Consultation introuvable");
    }
}
