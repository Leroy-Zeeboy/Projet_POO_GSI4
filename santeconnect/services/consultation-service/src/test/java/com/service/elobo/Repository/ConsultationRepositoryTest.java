package com.service.elobo.Repository;

import com.service.elobo.Modele.Consultation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ConsultationRepositoryTest {

    @Autowired
    private ConsultationRepository consultationRepository;

    @Test
    void doit_sauvegarder_et_retrouver_une_consultation_par_son_id() {
        // Given
        Consultation consultation = Consultation.creer(
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.now().plusDays(3),
                "Suivi post-opératoire"
        );

        // When
        consultationRepository.save(consultation);
        Optional<Consultation> resultat = consultationRepository.findById(consultation.getId());

        // Then
        assertThat(resultat).isPresent();
        assertThat(resultat.get().getMotif()).isEqualTo("Suivi post-opératoire");
        assertThat(resultat.get().getPatientId()).isEqualTo(consultation.getPatientId());
    }
}
