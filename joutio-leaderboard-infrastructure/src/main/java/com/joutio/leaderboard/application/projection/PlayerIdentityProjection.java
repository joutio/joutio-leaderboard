package com.joutio.leaderboard.application.projection;

import com.joutio.leaderboard.domain.model.PlayerIdentity;
import com.joutio.leaderboard.domain.port.out.PlayerIdentityRepositoryPort;
import com.joutio.player.domain.event.PlayerProfileEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Read model local du pays des joueurs, copié depuis les événements du profil pour le filtre « pays » du classement
 * (exception de l'ADR 0002 § 5), sans jamais interroger {@code joutio-player} en bloquant.
 */
@Component
@ProcessingGroup("player-identity-projection")
public class PlayerIdentityProjection {

    private static final Logger logger = LoggerFactory.getLogger(PlayerIdentityProjection.class);

    private final PlayerIdentityRepositoryPort playerIdentityRepositoryPort;

    public PlayerIdentityProjection(PlayerIdentityRepositoryPort playerIdentityRepositoryPort) {
        this.playerIdentityRepositoryPort = playerIdentityRepositoryPort;
    }

    @EventHandler
    @Transactional
    public void on(PlayerProfileEvent event, @Timestamp Instant at) {
        String country = event.profile().country();
        PlayerIdentity current = playerIdentityRepositoryPort.findById(event.userId()).orElse(null);
        if (current == null || !java.util.Objects.equals(current.country(), country)) {
            playerIdentityRepositoryPort.save(new PlayerIdentity(event.userId(), country), at);
        }
    }
}
