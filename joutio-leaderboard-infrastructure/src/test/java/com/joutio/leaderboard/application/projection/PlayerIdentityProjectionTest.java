package com.joutio.leaderboard.application.projection;

import com.joutio.leaderboard.domain.model.PlayerIdentity;
import com.joutio.leaderboard.domain.port.out.PlayerIdentityRepositoryPort;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.model.PlayerProfile;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test du read model local du pays : alimenté par les événements profil, sans aucune query
 * cross-service bloquante (l'ancien {@code findIdentities(...).join()} est interdit — voir
 * {@code docs/backend/anti-patterns.md}).
 */
class PlayerIdentityProjectionTest {

    private final PlayerIdentityRepositoryPort repository = mock(PlayerIdentityRepositoryPort.class);
    private final PlayerIdentityProjection projection = new PlayerIdentityProjection(repository);

    @Test
    void countryUpdated_storesTheNormalizedCountry() {
        when(repository.findById("user-1")).thenReturn(Optional.of(new PlayerIdentity("user-1", "BE")));

        Instant updatedAt = Instant.parse("2026-09-20T10:00:00Z");
        projection.on(changed("FR", updatedAt), updatedAt);

        ArgumentCaptor<PlayerIdentity> identity = ArgumentCaptor.forClass(PlayerIdentity.class);
        verify(repository).save(identity.capture(), eq(updatedAt));
        assertThat(identity.getValue().country()).isEqualTo("FR");
    }

    @Test
    void countryUpdated_createsAMissingRow() {
        when(repository.findById(any())).thenReturn(Optional.empty());

        Instant updatedAt = Instant.parse("2026-09-20T10:00:00Z");
        projection.on(changed("FR", updatedAt), updatedAt);

        verify(repository).save(new PlayerIdentity("user-1", "FR"), updatedAt);
    }

    @Test
    void sameCountry_writesNothing() {
        when(repository.findById("user-1")).thenReturn(Optional.of(new PlayerIdentity("user-1", "FR")));

        Instant updatedAt = Instant.parse("2026-09-20T10:00:00Z");
        projection.on(changed("FR", updatedAt), updatedAt);

        verify(repository, org.mockito.Mockito.never()).save(any(), any());
    }

    private static PlayerProfileEvent changed(String country, Instant at) {
        return new PlayerProfileEvent.PlayerProfileChangedEvent("user-1",
                new PlayerProfile("user-1", "Alpha", null, null, country, null, null, 0), at);
    }
}
