package com.joutio.leaderboard.application.projection;

import com.joutio.leaderboard.application.port.out.PlayerFollowRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.event.PlayerFollowEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Les suivis en cours de player, copiés pour la portée « Suivis ». */
class PlayerFollowProjectionTest {

    private static final Instant AT = Instant.parse("2026-12-22T10:00:00Z");

    private final PlayerFollowRepositoryPort follows = mock(PlayerFollowRepositoryPort.class);
    private final PlayerFollowProjection projection = new PlayerFollowProjection(follows);

    @Test
    void aFollowIsCopied_andAnUnfollowRemovesIt() {
        projection.on(new PlayerFollowEvent.PlayerFollowedEvent(player("alice"), player("bob"), AT));
        projection.on(new PlayerFollowEvent.PlayerUnfollowedEvent(player("alice"), player("carol"), AT));

        verify(follows).save(new PlayerIdentifier("alice"), new PlayerIdentifier("bob"));
        verify(follows).delete(new PlayerIdentifier("alice"), new PlayerIdentifier("carol"));
    }

    private static com.joutio.player.domain.identifier.PlayerIdentifier player(String id) {
        return new com.joutio.player.domain.identifier.PlayerIdentifier(id);
    }
}
