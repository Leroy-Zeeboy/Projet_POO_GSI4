package fr.logecampus.notification.infrastructure.redis;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.domaine.Canal;
import fr.logecampus.notification.domaine.DepotPreferences;
import fr.logecampus.notification.domaine.Preferences;
import fr.logecampus.notification.domaine.TypeNotification;

/** Préférences dans un hash Redis : type → canaux séparés par des virgules (vide = aucun canal). */
@Component
class PreferencesRedis implements DepotPreferences {

    private final StringRedisTemplate redis;

    PreferencesRedis(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Preferences lire(String utilisateurId) {
        Map<Object, Object> brut = redis.opsForHash().entries(cle(utilisateurId));
        Map<TypeNotification, Set<Canal>> canaux = new EnumMap<>(TypeNotification.class);
        brut.forEach((type, valeur) -> {
            try {
                canaux.put(TypeNotification.valueOf((String) type), canaux((String) valeur));
            } catch (IllegalArgumentException e) {
                // Type retiré depuis l'enregistrement : ignoré, la valeur par défaut s'applique.
            }
        });
        return new Preferences(canaux);
    }

    @Override
    public void enregistrer(String utilisateurId, Preferences preferences) {
        Map<String, String> valeurs = preferences.canaux().entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().name(),
                        e -> e.getValue().stream().map(Canal::name).sorted().collect(Collectors.joining(","))));
        redis.opsForHash().putAll(cle(utilisateurId), valeurs);
    }

    private static Set<Canal> canaux(String valeur) {
        Set<Canal> canaux = EnumSet.noneOf(Canal.class);
        if (valeur != null && !valeur.isBlank()) {
            for (String c : valeur.split(",")) {
                canaux.add(Canal.valueOf(c.strip()));
            }
        }
        return canaux;
    }

    private static String cle(String utilisateurId) {
        return "notification:preferences:" + utilisateurId;
    }
}
