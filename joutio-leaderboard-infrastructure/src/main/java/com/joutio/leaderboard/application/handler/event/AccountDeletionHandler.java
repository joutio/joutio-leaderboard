package com.joutio.leaderboard.application.handler.event;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.leaderboard.application.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.application.port.out.PlayerCountryRepositoryPort;
import com.joutio.leaderboard.application.port.out.PlayerFollowRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Retire un compte supprimé de tous les classements, sa copie de pays et ses suivis (dans les deux sens). */
@Component
@ProcessingGroup("account-deletion-leaderboard")
public class AccountDeletionHandler {

    private final LeaderboardRepositoryPort leaderboards;
    private final PlayerCountryRepositoryPort countries;
    private final PlayerFollowRepositoryPort follows;

    public AccountDeletionHandler(LeaderboardRepositoryPort leaderboards, PlayerCountryRepositoryPort countries,
                                  PlayerFollowRepositoryPort follows) {
        this.leaderboards = leaderboards;
        this.countries = countries;
        this.follows = follows;
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserAccountDeletedEvent event) {
        PlayerIdentifier playerId = new PlayerIdentifier(event.userId().value());
        leaderboards.deleteByPlayer(playerId);
        countries.delete(playerId);
        follows.deleteByPlayer(playerId);
    }
}
