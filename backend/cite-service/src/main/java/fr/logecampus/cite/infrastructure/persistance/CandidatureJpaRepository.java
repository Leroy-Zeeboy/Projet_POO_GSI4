package fr.logecampus.cite.infrastructure.persistance;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface CandidatureJpaRepository extends JpaRepository<CandidatureJpa, UUID> {

    List<CandidatureJpa> findBySessionId(UUID sessionId);

    List<CandidatureJpa> findBySessionIdAndEtatIn(UUID sessionId, Collection<String> etats);

    List<CandidatureJpa> findByEtudiantId(String etudiantId);

    boolean existsBySessionIdAndEtudiantId(UUID sessionId, String etudiantId);

    long countBySessionIdAndEtat(UUID sessionId, String etat);

    boolean existsBySessionIdAndChambreAndEtat(UUID sessionId, String chambre, String etat);

    @Query("select c from CandidatureJpa c where c.etat = 'ATTRIBUEE' and c.accepteeLe is null "
            + "and c.dateLimiteAcceptation < :maintenant")
    List<CandidatureJpa> attributionsExpirees(Instant maintenant);
}
