package fr.logecampus.notification.domaine;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Préférences par type d'événement (EF-63). Par défaut, tous les canaux sont actifs ;
 * le centre de notifications reçoit toujours la notification, quelles que soient les préférences.
 */
public record Preferences(Map<TypeNotification, Set<Canal>> canaux) {

    public Preferences {
        EnumMap<TypeNotification, Set<Canal>> copie = new EnumMap<>(TypeNotification.class);
        for (TypeNotification type : TypeNotification.values()) {
            Set<Canal> choisis = canaux == null ? null : canaux.get(type);
            copie.put(type, Collections.unmodifiableSet(
                    choisis == null ? EnumSet.allOf(Canal.class) : enumSet(choisis)));
        }
        canaux = Collections.unmodifiableMap(copie);
    }

    public static Preferences parDefaut() {
        return new Preferences(Map.of());
    }

    public Set<Canal> canauxPour(TypeNotification type) {
        return canaux.get(type);
    }

    private static Set<Canal> enumSet(Set<Canal> canaux) {
        return canaux.isEmpty() ? EnumSet.noneOf(Canal.class) : EnumSet.copyOf(canaux);
    }
}
