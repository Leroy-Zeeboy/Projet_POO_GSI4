package com.example.etatCivilPlus.citoyen.services.implementation;

import com.example.etatCivilPlus.citoyen.dto.CitoyenDTO;
import com.example.etatCivilPlus.citoyen.dto.CitoyenEtatCivilProjectionDTO;
import com.example.etatCivilPlus.citoyen.dto.CitoyenRequest;
import com.example.etatCivilPlus.citoyen.enums.CitoyenErrorCode;
import com.example.etatCivilPlus.citoyen.enums.CitoyenProjectionSource;
import com.example.etatCivilPlus.citoyen.enums.CitoyenProjectionStatus;
import com.example.etatCivilPlus.citoyen.model.CitoyenEtatCivilProjection;
import com.example.etatCivilPlus.citoyen.model.Citoyen;
import com.example.etatCivilPlus.citoyen.repository.CitoyenEtatCivilProjectionRepository;
import com.example.etatCivilPlus.citoyen.repository.CitoyenRepository;
import com.example.etatCivilPlus.citoyen.services.interfaces.CitoyenService;
import com.example.etatCivilPlus.exceptions.AppException;
import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CitoyenServiceImpl implements CitoyenService {

    private final CitoyenRepository citoyenRepository;
    private final CitoyenEtatCivilProjectionRepository projectionRepository;

    public CitoyenServiceImpl(CitoyenRepository citoyenRepository,
                              CitoyenEtatCivilProjectionRepository projectionRepository) {
        this.citoyenRepository = citoyenRepository;
        this.projectionRepository = projectionRepository;
    }

    @Override
    public List<CitoyenDTO> findAll() {
        return citoyenRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CitoyenDTO findById(Long id) {
        Citoyen citoyen = citoyenRepository.findById(id)
                .orElseThrow(() -> new AppException(CitoyenErrorCode.CITOYEN_NOT_FOUND, id));
        return toDTO(citoyen);
    }

    @Override
    public List<CitoyenEtatCivilProjectionDTO> evenementsEtatCivil(Long id) {
        if (!citoyenRepository.existsById(id)) {
            throw new AppException(CitoyenErrorCode.CITOYEN_NOT_FOUND, id);
        }
        return projectionRepository
                .findByCitoyenIdOrderByOccurredAtDesc(id.toString()).stream()
                .map(projection -> new CitoyenEtatCivilProjectionDTO(
                        projection.getSourceType(),
                        projection.getAggregateId(),
                        projection.getEventId(),
                        projection.getEventType(),
                        projection.getNumero(),
                        projection.getNumeroNational(),
                        projection.getTypeActe(),
                        projection.getStatut(),
                        projection.getOccurredAt()))
                .toList();
    }

    @Override
    public List<CitoyenDTO> searchByNom(String nom) {
        return citoyenRepository.findByNomContainingIgnoreCase(nom).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CitoyenDTO create(CitoyenRequest request) {
        if (citoyenRepository.existsByEmail(request.email())) {
            throw new AppException(CitoyenErrorCode.EMAIL_ALREADY_USED);
        }
        Citoyen citoyen = new Citoyen(
                request.nom(),
                request.prenoms(),
                request.dateNaissance(),
                request.lieuNaissance(),
                request.sexe(),
                request.nationalite(),
                request.adresse(),
                request.email(),
                request.telephone()
        );
        Citoyen saved = citoyenRepository.save(citoyen);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public CitoyenDTO update(Long id, CitoyenRequest request) {
        Citoyen citoyen = citoyenRepository.findById(id)
                .orElseThrow(() -> new AppException(CitoyenErrorCode.CITOYEN_NOT_FOUND, id));
        citoyen.setNom(request.nom());
        citoyen.setPrenoms(request.prenoms());
        citoyen.setDateNaissance(request.dateNaissance());
        citoyen.setLieuNaissance(request.lieuNaissance());
        citoyen.setSexe(request.sexe());
        citoyen.setNationalite(request.nationalite());
        citoyen.setAdresse(request.adresse());
        citoyen.setEmail(request.email());
        citoyen.setTelephone(request.telephone());
        Citoyen updated = citoyenRepository.save(citoyen);
        return toDTO(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!citoyenRepository.existsById(id)) {
            throw new AppException(CitoyenErrorCode.CITOYEN_NOT_FOUND, id);
        }
        citoyenRepository.deleteById(id);
    }

    @Override
    public List<CitoyenDTO> rechercherDoublons(String nom, LocalDate dateNaissance, String lieuNaissance) {
        String nomNormalise = nom.trim().toLowerCase(Locale.ROOT);
        return citoyenRepository.findAll().stream()
                .filter(c -> c.getNom().toLowerCase(Locale.ROOT).contains(nomNormalise))
                .filter(c -> dateNaissance == null || dateNaissance.equals(c.getDateNaissance()))
                .filter(c -> lieuNaissance == null || c.getLieuNaissance().equalsIgnoreCase(lieuNaissance.trim()))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void projeterEvenement(BusinessEvent event) {
        boolean declaration = EventTypes.NAISSANCE_DECLAREE.equals(event.eventType());
        String sourceType = declaration
                ? CitoyenProjectionSource.DECLARATION.name() : CitoyenProjectionSource.ACTE.name();
        String aggregateId = required(event.payload(), declaration ? "declarationId" : "acteId");
        String projectionKey = sourceType + ":" + aggregateId;
        CitoyenEtatCivilProjection projection = projectionRepository.findById(projectionKey)
                .orElseGet(CitoyenEtatCivilProjection::new);
        if (projection.getOccurredAt() != null && event.occurredAt().isBefore(projection.getOccurredAt())) return;

        projection.setProjectionKey(projectionKey);
        projection.setSourceType(sourceType);
        projection.setAggregateId(aggregateId);
        projection.setCitoyenId(required(event.payload(), "citoyenId"));
        projection.setEventId(event.eventId());
        projection.setEventType(event.eventType());
        projection.setNumero(optional(event.payload().get("numero"), projection.getNumero()));
        projection.setNumeroNational(optional(event.payload().get("numeroNational"), projection.getNumeroNational()));
        projection.setTypeActe(optional(event.payload().get("type"), projection.getTypeActe()));
        projection.setStatut(projectionStatus(event));
        projection.setOccurredAt(event.occurredAt());
        projectionRepository.save(projection);
    }

    private String required(java.util.Map<String, Object> payload, String field) {
        Object value = payload.get(field);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("Business event is missing " + field);
        }
        return value.toString();
    }

    private String optional(Object value, String currentValue) {
        return value == null ? currentValue : value.toString();
    }

    private String projectionStatus(BusinessEvent event) {
        Object status = event.payload().get("statutValidite");
        if (status == null) status = event.payload().get("statut");
        if (status != null) return status.toString();
        if (EventTypes.ACTE_REVOQUE.equals(event.eventType())) return CitoyenProjectionStatus.REVOQUE.name();
        return (EventTypes.ACTE_SIGNE.equals(event.eventType())
                ? CitoyenProjectionStatus.ACTIF : CitoyenProjectionStatus.DECLAREE).name();
    }

    private CitoyenDTO toDTO(Citoyen citoyen) {
        return new CitoyenDTO(
                citoyen.getId(),
                citoyen.getNom(),
                citoyen.getPrenoms(),
                citoyen.getDateNaissance(),
                citoyen.getLieuNaissance(),
                citoyen.getSexe(),
                citoyen.getNationalite(),
                citoyen.getAdresse(),
                citoyen.getEmail(),
                citoyen.getTelephone(),
                citoyen.getCreatedAt(),
                citoyen.getUpdatedAt()
        );
    }
}
