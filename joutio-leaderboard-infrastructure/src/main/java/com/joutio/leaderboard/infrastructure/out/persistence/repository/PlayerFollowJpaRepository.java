package com.joutio.leaderboard.infrastructure.out.persistence.repository;

import com.joutio.leaderboard.infrastructure.out.persistence.entity.PlayerFollowJpaEntity;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.PlayerFollowKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerFollowJpaRepository extends JpaRepository<PlayerFollowJpaEntity, PlayerFollowKey> {

    void deleteByFollowerId(String followerId);

    void deleteByFollowedId(String followedId);
}
