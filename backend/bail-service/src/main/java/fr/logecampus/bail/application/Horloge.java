package fr.logecampus.bail.application;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.stereotype.Component;

/** Dates stockées en UTC ; le « jour » métier (visites, préavis) est celui d'Africa/Douala. */
@Component
public class Horloge {

    private static final ZoneId DOUALA = ZoneId.of("Africa/Douala");

    private final Clock clock;

    public Horloge(Clock clock) {
        this.clock = clock;
    }

    public Instant maintenant() {
        return clock.instant();
    }

    public LocalDate aujourdhui() {
        return LocalDate.ofInstant(clock.instant(), DOUALA);
    }
}
