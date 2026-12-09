package com.joutio.leaderboard.application.handler.event;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.domain.port.out.PlayerCountryRepositoryPort;
import com.joutio.identity.domain.event.UserEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Retire un compte supprimé de tous les classements et sa copie de pays. */
@Component
@ProcessingGroup("account-deletion-leaderboard")
public class AccountDeletionHandler {

    private final LeaderboardRepositoryPort leaderboards;
    private final PlayerCountryRepositoryPort countries;

    public AccountDeletionHandler(LeaderboardRepositoryPort leaderboards, PlayerCountryRepositoryPort countries) {
        this.leaderboards = leaderboards;
        this.countries = countries;
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserAccountDeletedEvent event) {
        PlayerIdentifier playerId = new PlayerIdentifier(event.userId().value());
        leaderboards.deleteByPlayer(playerId);
        countries.delete(playerId);
    }
}
