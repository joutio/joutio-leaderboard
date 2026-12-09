package com.joutio.leaderboard.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Classement depuis toujours : XP cumulée dans le sujet. */
@Getter
@Setter
@Entity
@Table(name = "topic_leaderboard_entry")
public class AllTimeLeaderboardJpaEntity implements LeaderboardRow {

    @Id
    @Column(name = "entry_id", nullable = false)
    private String entryId;

    @Column(name = "topic_id", nullable = false)
    private String topicId;

    @Column(name = "player_id", nullable = false)
    private String playerId;

    @Column(name = "xp", nullable = false)
    private int xp;

    @Column(name = "country", length = 60)
    private String country;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
