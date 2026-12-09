package com.joutio.leaderboard.domain.query;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.domain.model.Xp;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;

/**
 * Un joueur dans le classement d'un sujet, pour une période : son XP et son pays (filtre « pays »). Le client compose
 * pseudonyme et avatar depuis la ressource {@code profile}.
 */
@QueryModel
public record LeaderboardEntry(TopicIdentifier topicId, PlayerIdentifier playerId, Xp xp, @Nullable CountryCode country) {

    public static LeaderboardEntry empty(TopicIdentifier topicId, PlayerIdentifier playerId) {
        return new LeaderboardEntry(topicId, playerId, Xp.none(), null);
    }

    /** Après un duel : l'XP gagnée s'ajoute, le pays connu à cet instant remplace l'ancien. */
    public LeaderboardEntry after(Xp gained, @Nullable CountryCode currentCountry) {
        return new LeaderboardEntry(topicId, playerId, xp.plus(gained), currentCountry);
    }
}
