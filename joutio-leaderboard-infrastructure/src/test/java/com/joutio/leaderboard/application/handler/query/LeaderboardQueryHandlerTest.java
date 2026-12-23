package com.joutio.leaderboard.application.handler.query;

import com.joutio.leaderboard.application.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.application.port.out.PlayerCountryRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.domain.model.LeaderboardAudience;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.LeaderboardScope;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.leaderboard.domain.query.LeaderboardQuery;
import com.joutio.leaderboard.domain.query.LeaderboardRank;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** La portée devient l'audience du lecteur ; chaque ligne d'une page reçoit son rang. */
class LeaderboardQueryHandlerTest {

    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");
    private static final PlayerIdentifier READER = new PlayerIdentifier("alice");
    private static final CountryCode FR = new CountryCode("FR");

    private final LeaderboardRepositoryPort leaderboards = mock(LeaderboardRepositoryPort.class);
    private final PlayerCountryRepositoryPort countries = mock(PlayerCountryRepositoryPort.class);
    private final LeaderboardQueryHandler handler = new LeaderboardQueryHandler(leaderboards, countries);

    @Test
    void aPageRanksItsRowsAfterThePreviousPages() {
        LeaderboardEntry bob = LeaderboardEntry.empty(TOPIC, new PlayerIdentifier("bob"));
        LeaderboardEntry carol = LeaderboardEntry.empty(TOPIC, new PlayerIdentifier("carol"));
        when(countries.find(READER)).thenReturn(Optional.of(FR));
        when(leaderboards.page(TOPIC, LeaderboardPeriod.allTime(), LeaderboardAudience.of(FR), 2, 20))
                .thenReturn(new SearchResponse<>(List.of(bob, carol), 2, 20, 42, 3, List.of(), false, true, false));

        SearchResponse<LeaderboardRank> page = handler.handle(new LeaderboardQuery.GetTopicLeaderboardQuery(
                TOPIC, LeaderboardPeriod.allTime(), LeaderboardScope.COUNTRY, READER, 2, 20));

        assertThat(page.content()).containsExactly(new LeaderboardRank(bob, 41), new LeaderboardRank(carol, 42));
        assertThat(page.totalElements()).isEqualTo(42);
    }

    @Test
    void aReaderWithoutCountryIsRankedInTheWorld() {
        when(countries.find(READER)).thenReturn(Optional.empty());

        handler.handle(new LeaderboardQuery.GetTopicRankQuery(
                TOPIC, READER, LeaderboardPeriod.allTime(), LeaderboardScope.COUNTRY));

        verify(leaderboards).rankOf(TOPIC, READER, LeaderboardPeriod.allTime(), LeaderboardAudience.world());
    }
}
