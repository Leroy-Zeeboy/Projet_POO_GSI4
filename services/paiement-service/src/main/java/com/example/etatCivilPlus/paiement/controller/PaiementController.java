package com.example.etatCivilPlus.paiement.controller;

import com.example.etatCivilPlus.paiement.dto.DemandeCopieDTO;
import com.example.etatCivilPlus.paiement.dto.DemandeCopieRequest;
import com.example.etatCivilPlus.paiement.model.DemandeCopie;
import com.example.etatCivilPlus.paiement.repository.DemandeCopieRepository;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import com.example.etatCivilPlus.clients.ActeClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

	private final DemandeCopieRepository repository;
	private final OutboxWriter outboxWriter;
	private final ActeClient acteClient;

	public PaiementController(DemandeCopieRepository repository, OutboxWriter outboxWriter,
							 ActeClient acteClient) {
		this.repository = repository;
		this.outboxWriter = outboxWriter;
		this.acteClient = acteClient;
	}

	@GetMapping("/info")
	public String info() {
		return "paiement-service";
	}

	@GetMapping("/demandes")
	public List<DemandeCopieDTO> demandes() {
		return repository.findAll().stream().map(this::toDTO).toList();
	}

	@GetMapping("/demandes/citoyen/{citoyenId}")
	public List<DemandeCopieDTO> demandesCitoyen(@PathVariable String citoyenId) {
		return repository.findByCitoyenId(citoyenId).stream().map(this::toDTO).toList();
	}

	@PostMapping("/demandes")
	@Transactional
	public ResponseEntity<DemandeCopieDTO> creer(@Valid @RequestBody DemandeCopieRequest request) {
		var acte = InterserviceCalls.call("acte-service", () -> acteClient.getById(request.acteId()));
		if (!request.citoyenId().equals(acte.citoyenId())) {
			throw new org.springframework.web.server.ResponseStatusException(
					HttpStatus.CONFLICT, "The act belongs to a different citizen");
		}
		if (!acte.immuable() || !"ACTIF".equals(acte.statutValidite())) {
			throw new org.springframework.web.server.ResponseStatusException(
					HttpStatus.CONFLICT, "Only a signed and active act can be paid for");
		}
		DemandeCopie demande = new DemandeCopie();
		demande.setCitoyenId(request.citoyenId());
		demande.setActeId(request.acteId());
		demande.setTypeCopie(request.typeCopie());
		demande.setModeRetrait(request.modeRetrait());
		demande.setOperateur(request.operateur() == null ? "GUICHET" : request.operateur());
		demande.setMontant(request.montant() == null ? BigDecimal.ZERO : request.montant());
		demande.setEmail(request.email());
		demande.setTelephone(request.telephone());
		demande.setStatut("GUICHET".equalsIgnoreCase(demande.getOperateur()) ? "CONFIRME" : "EN_ATTENTE");
		if ("GUICHET".equalsIgnoreCase(demande.getOperateur())) {
			demande.setDateTransaction(LocalDateTime.now());
		}
		DemandeCopie saved = repository.save(demande);
		publierAudit(saved, "CREATION");
		if ("CONFIRME".equals(saved.getStatut())) {
			publierConfirmation(saved, acte);
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
	}

	@PostMapping("/callbacks/{callbackId}")
	@Transactional
	public ResponseEntity<DemandeCopieDTO> callback(@PathVariable String callbackId,
												 @RequestBody Map<String, String> body) {
		if (body == null || !List.of("CONFIRME", "ECHEC").contains(body.get("statut"))) {
			return ResponseEntity.badRequest().build();
		}
		var existing = repository.findByCallbackId(callbackId);
		if (existing.isPresent()) {
			return ResponseEntity.ok(toDTO(existing.get()));
		}
		Long demandeId;
		try {
			demandeId = Long.valueOf(body.get("demandeId"));
		} catch (NumberFormatException | NullPointerException e) {
			return ResponseEntity.badRequest().build();
		}
		return repository.findById(demandeId).map(demande -> {
			if ("CONFIRME".equals(demande.getStatut()) || "ECHEC".equals(demande.getStatut())) {
				return ResponseEntity.status(HttpStatus.CONFLICT).<DemandeCopieDTO>build();
			}
			demande.setCallbackId(callbackId);
			demande.setStatut(body.get("statut"));
			demande.setDateTransaction(LocalDateTime.now());
			DemandeCopie saved = repository.save(demande);
			publierAudit(saved, "ECHEC".equals(saved.getStatut()) ? "ECHEC" : "CONFIRMATION");
			if ("CONFIRME".equals(saved.getStatut())) {
				var acte = InterserviceCalls.call("acte-service", () -> acteClient.getById(saved.getActeId()));
				publierConfirmation(saved, acte);
			}
			return ResponseEntity.ok(toDTO(saved));
		}).orElse(ResponseEntity.notFound().build());
	}

	private DemandeCopieDTO toDTO(DemandeCopie demande) {
		return new DemandeCopieDTO(
				demande.getId(),
				demande.getCitoyenId(),
				demande.getActeId(),
				demande.getTypeCopie(),
				demande.getModeRetrait(),
				demande.getOperateur(),
				demande.getMontant(),
				demande.getStatut(),
				demande.getCallbackId(),
				demande.getDateTransaction(),
				demande.getCreatedAt()
		);
	}

	private void publierConfirmation(DemandeCopie demande, ActeClient.ActeView acte) {
		outboxWriter.enqueueEvent("paiement-service", EventTypes.PAIEMENT_CONFIRME, EventPayload.of(
				"paiementId", demande.getId(),
				"acteId", demande.getActeId(),
				"citoyenId", demande.getCitoyenId(),
				"montant", demande.getMontant(),
				"operateur", demande.getOperateur(),
				"callbackId", demande.getCallbackId(),
				"dateTransaction", demande.getDateTransaction()
		));
		Map<String, Object> notification = EventPayload.of(
				"destinataire", demande.getCitoyenId(),
				"citoyenId", demande.getCitoyenId(),
				"email", demande.getEmail(),
				"telephone", demande.getTelephone(),
				"sujet", "Paiement confirme",
				"contenu", "Le paiement de la demande " + demande.getId() + " est confirme."
		);
		if (demande.getTelephone() != null && !demande.getTelephone().isBlank()) {
			outboxWriter.enqueueCommand("paiement-service", "notification.sms.send", "notifications.sms", notification);
		}
		if (demande.getEmail() != null && !demande.getEmail().isBlank()) {
			outboxWriter.enqueueCommand("paiement-service", "notification.email.send", "notifications.email", notification);
		}
		outboxWriter.enqueueCommand("paiement-service", "document.pdf.generate", "generation.pdf",
				EventPayload.of("demandeId", demande.getId(),
						"acteId", acte.id(),
						"numeroNational", acte.numeroNational(),
						"numeroActe", acte.numero(),
						"typeActe", acte.type(),
						"typeCopie", demande.getTypeCopie(),
						"citoyenId", demande.getCitoyenId(),
						"dateActe", acte.date()));
	}

	private void publierAudit(DemandeCopie demande, String action) {
		outboxWriter.enqueueEvent("paiement-service", EventTypes.AUDIT_EVENEMENT, EventPayload.of(
				"aggregateType", "Paiement",
				"aggregateId", demande.getId(),
				"action", action,
				"acteId", demande.getActeId(),
				"citoyenId", demande.getCitoyenId(),
				"montant", demande.getMontant()
		));
	}

}
