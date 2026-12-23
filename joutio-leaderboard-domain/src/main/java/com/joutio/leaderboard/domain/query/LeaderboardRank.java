package com.joutio.leaderboard.domain.query;

import org.jmolecules.architecture.cqrs.QueryModel;

import java.util.ArrayList;
import java.util.List;

/** Une entrée et son rang (à partir de 1) dans la portée demandée ; les ex aequo sont départagés par id de joueur. */
@QueryModel
public record LeaderboardRank(LeaderboardEntry entry, int rank) {

    /**
     * Les entrées consécutives d'un classement, la première au rang {@code firstRank} : l'ordre étant total, le rang
     * d'une ligne est sa position.
     */
    public static List<LeaderboardRank> ranked(List<LeaderboardEntry> entries, int firstRank) {
        List<LeaderboardRank> ranks = new ArrayList<>();
        for (int index = 0; index < entries.size(); index++) {
            ranks.add(new LeaderboardRank(entries.get(index), firstRank + index));
        }
        return List.copyOf(ranks);
    }
}
