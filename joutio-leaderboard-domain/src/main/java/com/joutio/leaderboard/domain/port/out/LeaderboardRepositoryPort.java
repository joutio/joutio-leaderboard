package com.joutio.leaderboard.domain.port.out;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.LeaderboardScope;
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

    SearchResponse<LeaderboardEntry> page(TopicIdentifier topicId,
                                          LeaderboardPeriod period,
                                          LeaderboardScope scope,
                                          int page,
                                          int size);

    Optional<LeaderboardRank> rank(TopicIdentifier topicId,
                                   PlayerIdentifier playerId,
                                   LeaderboardPeriod period,
                                   LeaderboardScope scope);

    /** Le pays du joueur sur toutes ses entrées, toutes périodes. */
    void updateCountry(PlayerIdentifier playerId, @Nullable CountryCode country);

    void deleteByPlayer(PlayerIdentifier playerId);

    void deleteAll();
}
