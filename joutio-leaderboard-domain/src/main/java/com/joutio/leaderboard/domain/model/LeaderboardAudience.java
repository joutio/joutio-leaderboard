package com.joutio.leaderboard.domain.model;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import org.jmolecules.ddd.types.ValueObject;
import org.jspecify.annotations.Nullable;

/**
 * Les joueurs qu'un classement range, résolus depuis la portée et le lecteur ({@link LeaderboardScope#audienceOf}) :
 * tous ({@link #world()}), le lecteur et ceux qu'il suit ({@link #followedBy}), ou un pays ({@link #country}). Le
 * lecteur appartient toujours à sa propre audience.
 */
public record LeaderboardAudience(@Nullable PlayerIdentifier followerId, @Nullable CountryCode country)
        implements ValueObject {

    public static LeaderboardAudience world() {
        return new LeaderboardAudience(null, null);
    }

    /** Le lecteur et les joueurs qu'il suit (copie des suivis de player). */
    public static LeaderboardAudience followedBy(PlayerIdentifier readerId) {
        return new LeaderboardAudience(readerId, null);
    }

    public static LeaderboardAudience of(CountryCode country) {
        return new LeaderboardAudience(null, country);
    }
}
