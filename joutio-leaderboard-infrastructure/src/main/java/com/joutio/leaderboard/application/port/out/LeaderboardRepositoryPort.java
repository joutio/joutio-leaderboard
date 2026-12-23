package com.joutio.leaderboard.application.port.out;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.LeaderboardAudience;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.leaderboard.domain.query.LeaderboardRank;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Optional;

/** Les classements par sujet, depuis toujours et par mois. */
@SecondaryPort
public interface LeaderboardRepositoryPort {

    Optional<LeaderboardEntry> find(TopicIdentifier topicId, PlayerIdentifier playerId, LeaderboardPeriod period);

    void save(LeaderboardEntry entry, LeaderboardPeriod period, Instant updatedAt);

    /** Une page des entrées de l'audience, la meilleure XP d'abord, ex aequo départagés par id de joueur. */
    SearchResponse<LeaderboardEntry> page(TopicIdentifier topicId,
                                          LeaderboardPeriod period,
                                          LeaderboardAudience audience,
                                          int page,
                                          int size);

    /** Le rang du lecteur dans son audience ; vide sans entrée sur la période. */
    Optional<LeaderboardRank> rankOf(TopicIdentifier topicId,
                                     PlayerIdentifier readerId,
                                     LeaderboardPeriod period,
                                     LeaderboardAudience audience);

    /** Le pays du joueur sur toutes ses entrées, toutes périodes. */
    void updateCountry(PlayerIdentifier playerId, @Nullable CountryCode country);

    void deleteByPlayer(PlayerIdentifier playerId);

    void deleteAll();
}
