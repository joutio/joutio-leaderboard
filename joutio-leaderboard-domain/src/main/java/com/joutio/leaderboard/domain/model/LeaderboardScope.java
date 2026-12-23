package com.joutio.leaderboard.domain.model;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import org.jspecify.annotations.Nullable;

/** La portée d'un classement demandée par un lecteur : le monde, ceux qu'il suit, ou son pays. */
public enum LeaderboardScope {

    WORLD,
    /** Le lecteur et les joueurs qu'il suit. */
    FOLLOWING,
    /** Les joueurs du pays du lecteur ; le monde s'il n'en a déclaré aucun. */
    COUNTRY;

    /** Les joueurs classés pour ce lecteur, dont le pays est {@code readerCountry}. */
    public LeaderboardAudience audienceOf(PlayerIdentifier readerId, @Nullable CountryCode readerCountry) {
        return switch (this) {
            case WORLD -> LeaderboardAudience.world();
            case FOLLOWING -> LeaderboardAudience.followedBy(readerId);
            case COUNTRY -> readerCountry == null
                    ? LeaderboardAudience.world()
                    : LeaderboardAudience.of(readerCountry);
        };
    }
}
