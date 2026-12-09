package com.joutio.leaderboard.infrastructure.out.persistence.entity;

import java.time.Instant;

/** Une ligne de classement, depuis toujours ou d'un mois. */
public interface LeaderboardRow {

    String getEntryId();

    void setEntryId(String entryId);

    String getTopicId();

    void setTopicId(String topicId);

    String getPlayerId();

    void setPlayerId(String playerId);

    int getXp();

    void setXp(int xp);

    String getCountry();

    void setCountry(String country);

    void setUpdatedAt(Instant updatedAt);
}
