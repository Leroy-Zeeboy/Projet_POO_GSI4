package com.service.elobo.Service;

import com.service.elobo.Modele.Consultation;
import com.service.elobo.Repository.ConsultationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ConsultationService {

    private final ConsultationRepository consultationRepository;

    public ConsultationService(ConsultationRepository consultationRepository) {
        this.consultationRepository = consultationRepository;
    }

    @Transactional
    public Consultation planifier(UUID patientId, UUID medecinId, LocalDateTime dateHeure, String motif) {
        Consultation consultation = Consultation.creer(patientId, medecinId, dateHeure, motif);
        return consultationRepository.save(consultation);
    }

    @Transactional(readOnly = true)
    public Consultation obtenirParId(UUID id) {
        return consultationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Consultation introuvable"));
    }
}
