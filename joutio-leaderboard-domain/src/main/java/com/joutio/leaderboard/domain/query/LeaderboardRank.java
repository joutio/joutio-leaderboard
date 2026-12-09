package com.joutio.leaderboard.domain.query;

import org.jmolecules.architecture.cqrs.QueryModel;

/** Une entrée et son rang (à partir de 1) dans la portée demandée ; les ex aequo sont départagés par id de joueur. */
@QueryModel
public record LeaderboardRank(LeaderboardEntry entry, int rank) {
}
