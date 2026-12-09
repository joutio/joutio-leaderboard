package com.joutio.leaderboard.application.projection;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.Xp;
import com.joutio.leaderboard.domain.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.domain.port.out.PlayerCountryRepositoryPort;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.YearMonth;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LeaderboardProjectionTest {

    private static final Instant AT = Instant.parse("2026-12-03T10:00:00Z");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");
    private static final PlayerIdentifier ALICE = new PlayerIdentifier("alice");
    private static final CountryCode FR = new CountryCode("FR");

    private final LeaderboardRepositoryPort leaderboards = mock(LeaderboardRepositoryPort.class);
    private final PlayerCountryRepositoryPort countries = mock(PlayerCountryRepositoryPort.class);
    private final LeaderboardProjection projection = new LeaderboardProjection(leaderboards, countries);

    @Test
    void awardedXp_isAddedToAllTimeAndToTheMonth() {
        LeaderboardPeriod december = LeaderboardPeriod.of(YearMonth.of(2026, 12));
        when(countries.find(ALICE)).thenReturn(Optional.of(FR));
        when(leaderboards.find(TOPIC, ALICE, LeaderboardPeriod.allTime()))
                .thenReturn(Optional.of(new LeaderboardEntry(TOPIC, ALICE, new Xp(100), null)));
        when(leaderboards.find(TOPIC, ALICE, december)).thenReturn(Optional.empty());

        projection.on(new TopicProgressEvent.TopicXpAwardedEvent(
                new com.joutio.progression.domain.identifier.PlayerIdentifier("alice"),
                new com.joutio.progression.domain.identifier.TopicIdentifier("t1"),
                new GameIdentifier("g1"),
                new com.joutio.progression.domain.model.Xp(150),
                new com.joutio.progression.domain.model.Xp(50),
                AT));

        verify(leaderboards).save(new LeaderboardEntry(TOPIC, ALICE, new Xp(250), FR), LeaderboardPeriod.allTime(), AT);
        verify(leaderboards).save(new LeaderboardEntry(TOPIC, ALICE, new Xp(150), FR), december, AT);
    }

    @Test
    void countryChange_isCopiedAndSpreadToTheEntries() {
        projection.on(new PlayerProfileEvent.PlayerCountryUpdatedEvent(
                new com.joutio.player.domain.identifier.PlayerIdentifier("alice"),
                new com.joutio.player.domain.model.CountryCode("FR"),
                AT));

        verify(countries).save(ALICE, FR);
        verify(leaderboards).updateCountry(ALICE, FR);
    }

    @Test
    void removedCountry_isForgotten() {
        projection.on(new PlayerProfileEvent.PlayerCountryUpdatedEvent(
                new com.joutio.player.domain.identifier.PlayerIdentifier("alice"),
                null,
                AT));

        verify(countries).delete(ALICE);
        verify(leaderboards).updateCountry(ALICE, null);
    }
}
