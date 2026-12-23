package com.joutio.leaderboard.application.projection;

import com.joutio.leaderboard.application.port.out.PlayerFollowRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.event.PlayerFollowEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Les suivis en cours, copiés de player : la portée « Suivis » range le lecteur et ceux qu'il suit. */
@Component
@ProcessingGroup("leaderboard-follow-projection")
public class PlayerFollowProjection {

    private final PlayerFollowRepositoryPort follows;

    public PlayerFollowProjection(PlayerFollowRepositoryPort follows) {
        this.follows = follows;
    }

    @EventHandler
    @Transactional
    public void on(PlayerFollowEvent.PlayerFollowedEvent event) {
        follows.save(new PlayerIdentifier(event.followerId().value()), new PlayerIdentifier(event.followedId().value()));
    }

    @EventHandler
    @Transactional
    public void on(PlayerFollowEvent.PlayerUnfollowedEvent event) {
        follows.delete(new PlayerIdentifier(event.followerId().value()), new PlayerIdentifier(event.followedId().value()));
    }

    @ResetHandler
    @Transactional
    public void reset() {
        follows.deleteAll();
    }
}
