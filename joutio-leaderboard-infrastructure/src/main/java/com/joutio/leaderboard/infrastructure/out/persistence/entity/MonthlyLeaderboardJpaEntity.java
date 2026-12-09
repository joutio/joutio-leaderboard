package com.joutio.leaderboard.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Classement d'un mois : XP gagnée ce mois-là, historique conservé. */
@Getter
@Setter
@Entity
@Table(name = "topic_leaderboard_monthly_entry")
public class MonthlyLeaderboardJpaEntity implements LeaderboardRow {

    @Id
    @Column(name = "entry_id", nullable = false)
    private String entryId;

    @Column(name = "topic_id", nullable = false)
    private String topicId;

    @Column(name = "player_id", nullable = false)
    private String playerId;

    @Column(name = "month", nullable = false, length = 7)
    private String month;

    @Column(name = "xp", nullable = false)
    private int xp;

    @Column(name = "country", length = 60)
    private String country;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
