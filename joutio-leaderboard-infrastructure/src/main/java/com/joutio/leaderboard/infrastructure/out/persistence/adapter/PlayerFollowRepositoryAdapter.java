package com.joutio.leaderboard.infrastructure.out.persistence.adapter;

import com.joutio.leaderboard.application.port.out.PlayerFollowRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.PlayerFollowJpaEntity;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.PlayerFollowKey;
import com.joutio.leaderboard.infrastructure.out.persistence.repository.PlayerFollowJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@SecondaryAdapter
public class PlayerFollowRepositoryAdapter implements PlayerFollowRepositoryPort {

    private final PlayerFollowJpaRepository follows;

    public PlayerFollowRepositoryAdapter(PlayerFollowJpaRepository follows) {
        this.follows = follows;
    }

    @Override
    @Transactional
    public void save(PlayerIdentifier followerId, PlayerIdentifier followedId) {
        PlayerFollowJpaEntity row = new PlayerFollowJpaEntity();
        row.setFollowerId(followerId.value());
        row.setFollowedId(followedId.value());
        follows.save(row);
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier followerId, PlayerIdentifier followedId) {
        follows.deleteById(new PlayerFollowKey(followerId.value(), followedId.value()));
    }

    @Override
    @Transactional
    public void deleteByPlayer(PlayerIdentifier playerId) {
        follows.deleteByFollowerId(playerId.value());
        follows.deleteByFollowedId(playerId.value());
    }

    @Override
    @Transactional
    public void deleteAll() {
        follows.deleteAll();
    }
}
