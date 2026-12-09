package com.joutio.leaderboard.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Pays d'un joueur, copié de player. */
@Getter
@Setter
@Entity
@Table(name = "player_country")
public class PlayerCountryJpaEntity {

    @Id
    @Column(name = "player_id", nullable = false)
    private String playerId;

    @Column(name = "country", nullable = false, length = 60)
    private String country;
}
