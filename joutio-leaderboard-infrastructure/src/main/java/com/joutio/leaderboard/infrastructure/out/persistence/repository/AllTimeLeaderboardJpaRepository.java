package com.joutio.leaderboard.infrastructure.out.persistence.repository;

import com.joutio.leaderboard.infrastructure.out.persistence.entity.AllTimeLeaderboardJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface AllTimeLeaderboardJpaRepository extends JpaRepository<AllTimeLeaderboardJpaEntity, String>,
        JpaSpecificationExecutor<AllTimeLeaderboardJpaEntity> {

    List<AllTimeLeaderboardJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
