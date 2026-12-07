package fr.logecampus.paiement.application;

import java.util.List;
import java.util.function.Function;

/** Page de résultats (page à partir de 0). */
public record Page<T>(List<T> elements, int page, int taille, long total) {

    public <R> Page<R> map(Function<T, R> conversion) {
        return new Page<>(elements.stream().map(conversion).toList(), page, taille, total);
    }
}
