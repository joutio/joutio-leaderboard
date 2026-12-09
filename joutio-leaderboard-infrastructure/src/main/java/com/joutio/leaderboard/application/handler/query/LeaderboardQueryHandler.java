package com.joutio.leaderboard.application.handler.query;

import com.joutio.leaderboard.domain.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.leaderboard.domain.query.LeaderboardQuery;
import com.joutio.leaderboard.domain.query.LeaderboardRank;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LeaderboardQueryHandler {

    private final LeaderboardRepositoryPort leaderboards;

    public LeaderboardQueryHandler(LeaderboardRepositoryPort leaderboards) {
        this.leaderboards = leaderboards;
    }

    @QueryHandler
    public SearchResponse<LeaderboardEntry> handle(LeaderboardQuery.GetTopicLeaderboardQuery query) {
        return leaderboards.page(
                query.topicId(),
                query.period(),
                query.scope(),
                query.page(),
                query.size());
    }

    @QueryHandler
    public Optional<LeaderboardRank> handle(LeaderboardQuery.GetTopicRankQuery query) {
        return leaderboards.rank(
                query.topicId(),
                query.playerId(),
                query.period(),
                query.scope());
    }
}
