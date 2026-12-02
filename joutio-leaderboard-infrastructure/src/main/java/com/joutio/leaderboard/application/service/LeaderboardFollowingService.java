package com.joutio.leaderboard.application.service;

import com.joutio.leaderboard.domain.port.out.LeaderboardFollowingPort;
import com.joutio.microservice.core.infrastructure.axon.QueryResponseTypes;
import com.joutio.player.domain.model.FollowDirection;
import com.joutio.player.domain.model.FollowPage;
import com.joutio.player.domain.query.RelationQuery;
import org.axonframework.queryhandling.QueryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Adaptateur sortant inter-module : les 200 joueurs les plus récemment suivis, par la première page de
 * {@link RelationQuery.GetFollowsQuery} (player).
 */
@Service
public class LeaderboardFollowingService implements LeaderboardFollowingPort {

    private static final Logger logger = LoggerFactory.getLogger(LeaderboardFollowingService.class);
    private static final int FOLLOWING_LIMIT = 200;

    private final QueryGateway queryGateway;

    public LeaderboardFollowingService(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Override
    public List<String> getFollowingIds(String userId) {
        try {
            return queryGateway.query(
                            new RelationQuery.GetFollowsQuery(userId, FollowDirection.FOLLOWING, 0, FOLLOWING_LIMIT),
                            QueryResponseTypes.instanceOf(FollowPage.class))
                    .join().userIds();
        } catch (Exception exception) {
            logger.warn("Abonnements introuvables pour {} : {}", userId, exception.getMessage());
            return List.of();
        }
    }
}
