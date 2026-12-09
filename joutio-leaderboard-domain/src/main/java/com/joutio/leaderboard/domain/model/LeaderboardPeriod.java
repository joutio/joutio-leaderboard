package com.joutio.leaderboard.domain.model;

import org.jmolecules.ddd.types.ValueObject;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;

/** La période d'un classement : depuis toujours ({@code month} nul) ou un mois (UTC), dont l'historique est gardé. */
public record LeaderboardPeriod(@Nullable YearMonth month) implements ValueObject {

    public static LeaderboardPeriod allTime() {
        return new LeaderboardPeriod(null);
    }

    public static LeaderboardPeriod of(YearMonth month) {
        return new LeaderboardPeriod(month);
    }

    /** Le mois (UTC) d'un instant. */
    public static LeaderboardPeriod monthOf(Instant at) {
        return new LeaderboardPeriod(YearMonth.from(at.atZone(ZoneOffset.UTC)));
    }

    public boolean monthly() {
        return month != null;
    }
}
