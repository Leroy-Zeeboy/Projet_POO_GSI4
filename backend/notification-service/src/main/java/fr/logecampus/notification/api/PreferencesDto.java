package fr.logecampus.notification.api;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import fr.logecampus.notification.domaine.Canal;
import fr.logecampus.notification.domaine.Preferences;
import fr.logecampus.notification.domaine.TypeNotification;

/** Préférences par type d'événement (EF-63). Un type absent garde tous ses canaux. */
public record PreferencesDto(@NotNull(message = "La liste des préférences est obligatoire.")
        List<@Valid PreferenceType> preferences) {

    public record PreferenceType(@NotNull(message = "Le type est obligatoire.") TypeNotification type,
            @NotNull(message = "Les canaux sont obligatoires.") Set<Canal> canaux) {
    }

    static PreferencesDto depuis(Preferences p) {
        return new PreferencesDto(p.canaux().entrySet().stream()
                .map(e -> new PreferenceType(e.getKey(), e.getValue()))
                .toList());
    }

    Preferences versDomaine() {
        Map<TypeNotification, Set<Canal>> canaux = new EnumMap<>(TypeNotification.class);
        preferences.forEach(p -> canaux.put(p.type(), p.canaux()));
        return new Preferences(canaux);
    }
}
