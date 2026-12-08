package com.santeconnect.pharmacie_service.repository;

import com.santeconnect.pharmacie_service.entity.Lot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LotRepository extends JpaRepository<Lot, Long> {

    Optional<Lot> findByMedicamentIdAndNumeroLot(Long medicamentId, String numeroLot);

    @Query("""
            select l from Lot l
            where l.medicament.id = :medicamentId
              and l.quantiteRestante > 0
              and l.datePeremption >= :aujourdhui
            order by l.datePeremption asc, l.dateReception asc
            """)
    List<Lot> findLotsDisponiblesFefo(@Param("medicamentId") Long medicamentId,
                                      @Param("aujourdhui") LocalDate aujourdhui);

    @Query("""
            select coalesce(sum(l.quantiteRestante), 0) from Lot l
            where l.medicament.id = :medicamentId
              and l.datePeremption >= :aujourdhui
            """)
    long stockDisponible(@Param("medicamentId") Long medicamentId,
                         @Param("aujourdhui") LocalDate aujourdhui);
}