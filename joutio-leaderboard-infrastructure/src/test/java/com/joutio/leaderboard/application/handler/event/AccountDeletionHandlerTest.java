package com.joutio.leaderboard.application.handler.event;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.identity.domain.identifier.AccountDeletionIdentifier;
import com.joutio.identity.domain.identifier.UserIdentifier;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.domain.port.out.PlayerCountryRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AccountDeletionHandlerTest {

    private final LeaderboardRepositoryPort leaderboards = mock(LeaderboardRepositoryPort.class);
    private final PlayerCountryRepositoryPort countries = mock(PlayerCountryRepositoryPort.class);
    private final AccountDeletionHandler handler = new AccountDeletionHandler(leaderboards, countries);

    @Test
    void removesThePlayerFromEveryLeaderboard() {
        handler.on(new UserEvent.UserAccountDeletedEvent(
                new UserIdentifier("alice"),
                new AccountDeletionIdentifier("d1"),
                Instant.parse("2026-12-03T10:00:00Z")));

        verify(leaderboards).deleteByPlayer(new PlayerIdentifier("alice"));
        verify(countries).delete(new PlayerIdentifier("alice"));
    }
}
