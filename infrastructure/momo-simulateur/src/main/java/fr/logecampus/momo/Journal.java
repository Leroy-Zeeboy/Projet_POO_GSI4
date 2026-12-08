package fr.logecampus.momo;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

/** Relevé en mémoire des opérations terminées, lu par le rapprochement de paiement-service. */
@Component
public class Journal {

    public record Operation(String operateur, String referenceOperateur, String referenceClient, String nature,
            long montantFcfa, String statut, Instant le) {
    }

    private final List<Operation> operations = new CopyOnWriteArrayList<>();

    public void ajouter(Operation operation) {
        operations.add(operation);
    }

    /** Opérations de l'opérateur entre deux dates incluses (UTC). */
    public List<Operation> releve(String operateur, LocalDate du, LocalDate au) {
        Instant debut = du.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant fin = au.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return operations.stream()
                .filter(o -> o.operateur().equals(operateur) && !o.le().isBefore(debut) && o.le().isBefore(fin))
                .toList();
    }
}
