package fr.logecampus.commun.confidentialite;

import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;

/**
 * RG-02 : le téléphone du bailleur n'apparaît dans aucune réponse d'API.
 * Chaque service appelle {@link #champsInterdits(String)} sur son paquet « api » dans un test.
 */
public final class VerificationRg02 {

    /** Noms de champs interdits dans les DTO exposés (comparaison sans casse). */
    public static final Set<String> CHAMPS_INTERDITS = Set.of(
            "telephone", "telephonebailleur", "numeromobilemoney", "numeroretrait", "phone", "phonenumber");

    private VerificationRg02() {
    }

    /** Liste « Classe.champ » des champs interdits trouvés dans les classes du paquet. */
    public static List<String> champsInterdits(String paquet) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(
                    org.springframework.beans.factory.annotation.AnnotatedBeanDefinition beanDefinition) {
                return true;
            }
        };
        scanner.addIncludeFilter(new AssignableTypeFilter(Object.class));

        List<String> trouves = new ArrayList<>();
        for (BeanDefinition definition : scanner.findCandidateComponents(paquet)) {
            if (definition.getBeanClassName() == null || definition.getBeanClassName().endsWith("package-info")) {
                continue;
            }
            try {
                Class<?> type = Class.forName(definition.getBeanClassName());
                if (type.isRecord()) {
                    for (RecordComponent composant : type.getRecordComponents()) {
                        verifier(type, composant.getName(), trouves);
                    }
                } else {
                    for (Field champ : type.getDeclaredFields()) {
                        verifier(type, champ.getName(), trouves);
                    }
                }
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }
        return trouves;
    }

    private static void verifier(Class<?> type, String nom, List<String> trouves) {
        if (CHAMPS_INTERDITS.contains(nom.toLowerCase(Locale.ROOT))) {
            trouves.add(type.getSimpleName() + "." + nom);
        }
    }
}
