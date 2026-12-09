package com.joutio.leaderboard.infrastructure.out.persistence.repository;

import com.joutio.leaderboard.infrastructure.out.persistence.entity.MonthlyLeaderboardJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface MonthlyLeaderboardJpaRepository extends JpaRepository<MonthlyLeaderboardJpaEntity, String>,
        JpaSpecificationExecutor<MonthlyLeaderboardJpaEntity> {

    List<MonthlyLeaderboardJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
