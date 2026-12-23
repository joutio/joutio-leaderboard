package com.joutio.leaderboard.domain.query;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.LeaderboardScope;
import com.joutio.leaderboard.domain.query.LeaderboardQuery.GetTopicLeaderboardQuery;
import com.joutio.leaderboard.domain.query.LeaderboardQuery.GetTopicRankQuery;
import com.joutio.microservice.autoconfigure.jackson.JoutioJMoleculesModule;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

/** Les requêtes passent le bus en JSON : la période « depuis toujours » doit y survivre. */
class LeaderboardQueryJsonTest {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .registerModule(new JoutioJMoleculesModule());

    @Test
    void anAllTimeLeaderboardQueryKeepsItsPeriod() throws Exception {
        GetTopicLeaderboardQuery query = new GetTopicLeaderboardQuery(
                new TopicIdentifier("topic-naruto"),
                LeaderboardPeriod.allTime(),
                LeaderboardScope.FOLLOWING,
                new PlayerIdentifier("player-1"),
                0,
                20);

        GetTopicLeaderboardQuery read = mapper.readValue(mapper.writeValueAsString(query), GetTopicLeaderboardQuery.class);

        assertThat(read).isEqualTo(query);
    }

    @Test
    void aMonthlyRankQueryKeepsItsMonth() throws Exception {
        GetTopicRankQuery query = new GetTopicRankQuery(
                new TopicIdentifier("topic-naruto"),
                new PlayerIdentifier("player-1"),
                LeaderboardPeriod.of(YearMonth.of(2026, 12)),
                LeaderboardScope.COUNTRY);

        GetTopicRankQuery read = mapper.readValue(mapper.writeValueAsString(query), GetTopicRankQuery.class);

        assertThat(read).isEqualTo(query);
    }
}
