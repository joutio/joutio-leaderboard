package com.joutio.leaderboard.domain.query;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.LeaderboardScope;

/** Les lectures du classement, lues une fois (aucune ressource vivante). */
public sealed interface LeaderboardQuery {

    /**
     * Une page du classement d'un sujet ({@code SearchResponse<LeaderboardEntry>}), la meilleure XP d'abord, ex aequo
     * départagés par id de joueur.
     */
    record GetTopicLeaderboardQuery(
            TopicIdentifier topicId,
            LeaderboardPeriod period,
            LeaderboardScope scope,
            int page,
            int size
    ) implements LeaderboardQuery {
    }

    /** Le rang d'un joueur ({@code Optional<LeaderboardRank>}, vide hors de la portée ou sans XP sur la période). */
    record GetTopicRankQuery(
            TopicIdentifier topicId,
            PlayerIdentifier playerId,
            LeaderboardPeriod period,
            LeaderboardScope scope
    ) implements LeaderboardQuery {
    }
}
