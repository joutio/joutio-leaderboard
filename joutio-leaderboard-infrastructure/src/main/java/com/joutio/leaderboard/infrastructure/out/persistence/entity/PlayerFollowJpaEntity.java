package com.joutio.leaderboard.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Un suivi en cours, copié de player. */
@Getter
@Setter
@Entity
@Table(name = "player_follow")
@IdClass(PlayerFollowKey.class)
public class PlayerFollowJpaEntity {

    @Id
    @Column(name = "follower_id", nullable = false)
    private String followerId;

    @Id
    @Column(name = "followed_id", nullable = false)
    private String followedId;
}
