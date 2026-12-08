package com.joutio.leaderboard.application.projection;

import com.joutio.leaderboard.domain.model.PlayerIdentity;
import com.joutio.leaderboard.domain.model.TopicLeaderboardEntry;
import com.joutio.leaderboard.domain.port.out.LeaderboardAwardedGameRepositoryPort;
import com.joutio.leaderboard.domain.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.domain.port.out.PlayerIdentityRepositoryPort;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.model.PlayerProfile;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import com.joutio.progression.domain.model.TopicProgress;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TopicLeaderboardProjectionTest {

    private final LeaderboardRepositoryPort repository = mock(LeaderboardRepositoryPort.class);
    private final LeaderboardAwardedGameRepositoryPort awardedGames = mock(LeaderboardAwardedGameRepositoryPort.class);
    private final PlayerIdentityRepositoryPort playerIdentities = mock(PlayerIdentityRepositoryPort.class);

    private final TopicLeaderboardProjection projection =
            new TopicLeaderboardProjection(repository, awardedGames, playerIdentities);

    @Test
    void botGame_isNotRanked() {
        projection.on(xpAwarded(true));

        verifyNoInteractions(awardedGames, playerIdentities);
        verify(repository, never()).saveAllTime(any());
        verify(repository, never()).saveMonthly(any());
    }

    @Test
    void firstAward_writesAllTimeAndMonthlyEntries() {
        when(awardedGames.record("topic-1", "user-1", "game-1")).thenReturn(true);
        when(playerIdentities.findById("user-1"))
                .thenReturn(Optional.of(new PlayerIdentity("user-1", "FR")));
        when(repository.findByTopicAndUser("topic-1", "user-1")).thenReturn(Optional.empty());
        when(repository.findMonthlyByTopicAndUser("topic-1", "user-1", "2026-09")).thenReturn(Optional.empty());

        projection.on(xpAwarded(false));

        ArgumentCaptor<TopicLeaderboardEntry> allTime = ArgumentCaptor.forClass(TopicLeaderboardEntry.class);
        verify(repository).saveAllTime(allTime.capture());
        assertThat(allTime.getValue().totalXp()).isEqualTo(150);
        assertThat(allTime.getValue().country()).isEqualTo("FR");

        ArgumentCaptor<TopicLeaderboardEntry> monthly = ArgumentCaptor.forClass(TopicLeaderboardEntry.class);
        verify(repository).saveMonthly(monthly.capture());
        assertThat(monthly.getValue().month()).isEqualTo("2026-09");
        assertThat(monthly.getValue().monthlyXp()).isEqualTo(150);
    }

    @Test
    void replay_doesNotDoubleCount() {
        when(awardedGames.record("topic-1", "user-1", "game-1")).thenReturn(false);

        projection.on(xpAwarded(false));

        verify(repository, never()).saveAllTime(any());
        verify(repository, never()).saveMonthly(any());
    }

    @Test
    void unresolvedProfile_keepsStoredCountry() {
        when(awardedGames.record("topic-1", "user-1", "game-1")).thenReturn(true);
        when(playerIdentities.findById("user-1")).thenReturn(Optional.empty());
        TopicLeaderboardEntry stored = TopicLeaderboardEntry.builder()
                .entryId("topic-1::user-1")
                .topicId("topic-1")
                .userId("user-1")
                .totalXp(30)
                .country("BE")
                .updatedAt(Instant.parse("2026-09-01T00:00:00Z"))
                .build();
        when(repository.findByTopicAndUser("topic-1", "user-1")).thenReturn(Optional.of(stored));
        when(repository.findMonthlyByTopicAndUser("topic-1", "user-1", "2026-09")).thenReturn(Optional.empty());

        projection.on(xpAwarded(false));

        ArgumentCaptor<TopicLeaderboardEntry> allTime = ArgumentCaptor.forClass(TopicLeaderboardEntry.class);
        verify(repository).saveAllTime(allTime.capture());
        assertThat(allTime.getValue().country()).isEqualTo("BE");
        assertThat(allTime.getValue().totalXp()).isEqualTo(180);
    }

    @Test
    void profileCountryUpdated_refreshesDenormalizedCountry() {
        projection.on(new PlayerProfileEvent.PlayerProfileChangedEvent("user-1",
                new PlayerProfile("user-1", "Alpha", null, null, "FR", null, null, 0), Instant.parse("2026-09-20T10:00:00Z")));

        verify(repository).refreshCountry("user-1", "FR");
    }

    private TopicProgressChangedEvent xpAwarded(boolean botGame) {
        return new TopicProgressChangedEvent("user-1", "topic-1", "game-1", 150, 100, true, botGame,
                new TopicProgress("user-1", "topic-1", 150, 1, 0), Instant.parse("2026-09-15T10:00:00Z"));
    }
}
