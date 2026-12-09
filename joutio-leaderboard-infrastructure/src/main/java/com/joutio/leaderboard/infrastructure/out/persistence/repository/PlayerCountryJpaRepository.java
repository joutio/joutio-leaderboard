package com.joutio.leaderboard.infrastructure.out.persistence.repository;

import com.joutio.leaderboard.infrastructure.out.persistence.entity.PlayerCountryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerCountryJpaRepository extends JpaRepository<PlayerCountryJpaEntity, String> {
}
