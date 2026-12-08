package cm.concourscam.paiement;

import jakarta.persistence.LockModeType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaiementRepository extends JpaRepository<Paiement, UUID> {

    boolean existsByCandidatureIdAndStatut(UUID candidatureId, StatutPaiement statut);

    Optional<Paiement> findByReferenceOperateur(String referenceOperateur);

    List<Paiement> findByStatutAndExpireLeBefore(StatutPaiement statut, OffsetDateTime limite);

    /** Filtres facultatifs : un paramètre null est ignoré. */
    @Query("""
            select p from Paiement p
            where (:candidatId is null or p.candidatId = :candidatId)
              and (:etablissementId is null or p.etablissementId = :etablissementId)
              and (:candidatureId is null or p.candidatureId = :candidatureId)
              and (:concoursId is null or p.concoursId = :concoursId)
              and (:statut is null or p.statut = :statut)
            """)
    Page<Paiement> rechercher(@Param("candidatId") UUID candidatId,
                              @Param("etablissementId") UUID etablissementId,
                              @Param("candidatureId") UUID candidatureId,
                              @Param("concoursId") UUID concoursId,
                              @Param("statut") StatutPaiement statut,
                              Pageable pageable);

    /** Verrouille la ligne le temps de la transaction (évite de publier deux fois paiement.confirme). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Paiement p where p.id = :id")
    Optional<Paiement> verrouiller(@Param("id") UUID id);
}
