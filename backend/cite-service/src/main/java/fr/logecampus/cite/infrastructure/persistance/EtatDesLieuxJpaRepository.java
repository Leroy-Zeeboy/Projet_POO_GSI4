package fr.logecampus.cite.infrastructure.persistance;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface EtatDesLieuxJpaRepository extends JpaRepository<EtatDesLieuxJpa, UUID> {

    Optional<EtatDesLieuxJpa> findByCandidatureIdAndType(UUID candidatureId, String type);

    List<EtatDesLieuxJpa> findByCandidatureIdIn(Collection<UUID> candidatureIds);
}
