package com.service.elobo.Modele;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConsultationTest {

    @Test
    void doit_creer_une_consultation_planifiee_avec_des_donnees_valides() {
        UUID patientId = UUID.randomUUID();
        UUID medecinId = UUID.randomUUID();
        LocalDateTime dateFuture = LocalDateTime.now().plusDays(2);

        Consultation consultation = Consultation.creer(patientId, medecinId, dateFuture, "Contrôle annuel");

        assertThat(consultation.getId()).isNotNull();
        assertThat(consultation.getPatientId()).isEqualTo(patientId);
        assertThat(consultation.getMedecinId()).isEqualTo(medecinId);
        assertThat(consultation.getDateHeure()).isEqualTo(dateFuture);
        assertThat(consultation.getMotif()).isEqualTo("Contrôle annuel");
        assertThat(consultation.getStatut()).isEqualTo(StatutConsultation.PLANIFIEE);
    }

    @Test
    void doit_refuser_une_date_dans_le_passe() {
        LocalDateTime datePassee = LocalDateTime.now().minusHours(1);

        assertThatThrownBy(() ->
                Consultation.creer(UUID.randomUUID(), UUID.randomUUID(), datePassee, "Urgence")
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("La date de consultation ne peut pas être dans le passé");
    }

    @Test
    void doit_refuser_un_patient_ou_medecin_manquant() {
        LocalDateTime dateFuture = LocalDateTime.now().plusDays(1);

        assertThatThrownBy(() ->
                Consultation.creer(null, UUID.randomUUID(), dateFuture, "Contrôle")
        ).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() ->
                Consultation.creer(UUID.randomUUID(), null, dateFuture, "Contrôle")
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doit_refuser_un_motif_vide() {
        LocalDateTime dateFuture = LocalDateTime.now().plusDays(1);

        assertThatThrownBy(() ->
                Consultation.creer(UUID.randomUUID(), UUID.randomUUID(), dateFuture, "   ")
        ).isInstanceOf(IllegalArgumentException.class);
    }
}
