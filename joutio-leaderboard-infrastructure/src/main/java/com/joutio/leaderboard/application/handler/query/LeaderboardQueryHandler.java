package com.joutio.leaderboard.application.handler.query;

import com.joutio.leaderboard.application.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.application.port.out.PlayerCountryRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.model.LeaderboardAudience;
import com.joutio.leaderboard.domain.model.LeaderboardScope;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.leaderboard.domain.query.LeaderboardQuery;
import com.joutio.leaderboard.domain.query.LeaderboardRank;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Les lectures du classement : la portée demandée devient l'audience du lecteur (son pays copié de player), puis
 * chaque ligne reçoit son rang.
 */
@Component
public class LeaderboardQueryHandler {

    private final LeaderboardRepositoryPort leaderboards;
    private final PlayerCountryRepositoryPort countries;

    public LeaderboardQueryHandler(LeaderboardRepositoryPort leaderboards, PlayerCountryRepositoryPort countries) {
        this.leaderboards = leaderboards;
        this.countries = countries;
    }

    @QueryHandler
    public SearchResponse<LeaderboardRank> handle(LeaderboardQuery.GetTopicLeaderboardQuery query) {
        SearchResponse<LeaderboardEntry> entries = leaderboards.page(
                query.topicId(),
                query.period(),
                audienceOf(query.scope(), query.readerId()),
                query.page(),
                query.size());
        int firstRank = entries.pageNumber() * entries.pageSize() + 1;
        return new SearchResponse<>(
                LeaderboardRank.ranked(entries.content(), firstRank),
                entries.pageNumber(),
                entries.pageSize(),
                entries.totalElements(),
                entries.totalPages(),
                entries.sorts(),
                entries.first(),
                entries.last(),
                entries.empty());
    }

    @QueryHandler
    public Optional<LeaderboardRank> handle(LeaderboardQuery.GetTopicRankQuery query) {
        return leaderboards.rankOf(
                query.topicId(),
                query.readerId(),
                query.period(),
                audienceOf(query.scope(), query.readerId()));
    }

    private LeaderboardAudience audienceOf(LeaderboardScope scope, PlayerIdentifier readerId) {
        return scope.audienceOf(readerId, countries.find(readerId).orElse(null));
    }
}
