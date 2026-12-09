package com.joutio.leaderboard.domain.model;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import org.jmolecules.ddd.types.ValueObject;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * La portée d'un classement, résolue par le BFF : le monde, des joueurs nommés (les suivis du lecteur) ou un pays.
 * Les deux champs nuls : le monde.
 */
public record LeaderboardScope(@Nullable List<PlayerIdentifier> members, @Nullable CountryCode country)
        implements ValueObject {

    public LeaderboardScope {
        if (members != null) {
            members = List.copyOf(members);
        }
    }

    public static LeaderboardScope world() {
        return new LeaderboardScope(null, null);
    }

    public static LeaderboardScope membersOf(List<PlayerIdentifier> members) {
        return new LeaderboardScope(members, null);
    }

    public static LeaderboardScope countryOf(CountryCode country) {
        return new LeaderboardScope(null, country);
    }

    /** Une entrée de ce joueur, de ce pays, entre dans la portée. */
    public boolean includes(PlayerIdentifier playerId, @Nullable CountryCode playerCountry) {
        if (members != null) {
            return members.contains(playerId);
        }
        if (country != null) {
            return country.equals(playerCountry);
        }
        return true;
    }
}
