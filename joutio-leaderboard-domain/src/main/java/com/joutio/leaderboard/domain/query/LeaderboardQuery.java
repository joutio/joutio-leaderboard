package com.joutio.leaderboard.domain.query;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.LeaderboardScope;

/** Les lectures du classement, lues une fois (aucune ressource vivante). La portée est jugée pour le lecteur. */
public sealed interface LeaderboardQuery {

    /**
     * Une page du classement d'un sujet pour un lecteur ({@code SearchResponse<LeaderboardRank>}), la meilleure XP
     * d'abord, ex aequo départagés par id de joueur ; chaque ligne porte son rang dans la portée.
     */
    record GetTopicLeaderboardQuery(
            TopicIdentifier topicId,
            LeaderboardPeriod period,
            LeaderboardScope scope,
            PlayerIdentifier readerId,
            int page,
            int size
    ) implements LeaderboardQuery {
    }

    /** Le rang du lecteur ({@code Optional<LeaderboardRank>}, vide sans XP dans le sujet sur la période). */
    record GetTopicRankQuery(
            TopicIdentifier topicId,
            PlayerIdentifier readerId,
            LeaderboardPeriod period,
            LeaderboardScope scope
    ) implements LeaderboardQuery {
    }
}
