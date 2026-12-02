package com.joutio.leaderboard.infrastructure.out.persistence.mapper;

import com.joutio.leaderboard.domain.model.TopicLeaderboardEntry;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.TopicLeaderboardEntryEntity;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.TopicLeaderboardMonthlyEntryEntity;

/**
 * Mapper infrastructure — entités JPA (all-time, mensuelle) ⇄ {@link TopicLeaderboardEntry}.
 */
public final class TopicLeaderboardEntryMapper {

    private TopicLeaderboardEntryMapper() {
    }

    public static TopicLeaderboardEntry toDomain(TopicLeaderboardEntryEntity entity) {
        return TopicLeaderboardEntry.builder()
                .entryId(entity.getEntryId())
                .topicId(entity.getTopicId())
                .userId(entity.getUserId())
                .totalXp(entity.getTotalXp())
                .monthlyXp(0)
                .month(null)
                .country(entity.getCountry())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static TopicLeaderboardEntry toDomain(TopicLeaderboardMonthlyEntryEntity entity) {
        return TopicLeaderboardEntry.builder()
                .entryId(entity.getEntryId())
                .topicId(entity.getTopicId())
                .userId(entity.getUserId())
                .totalXp(0)
                .monthlyXp(entity.getMonthlyXp())
                .month(entity.getMonth())
                .country(entity.getCountry())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static TopicLeaderboardEntryEntity toEntity(TopicLeaderboardEntry entry) {
        TopicLeaderboardEntryEntity entity = new TopicLeaderboardEntryEntity();
        entity.setEntryId(entry.entryId());
        entity.setTopicId(entry.topicId());
        entity.setUserId(entry.userId());
        entity.setTotalXp(entry.totalXp());
        entity.setCountry(entry.country());
        entity.setUpdatedAt(entry.updatedAt());
        return entity;
    }

    public static TopicLeaderboardMonthlyEntryEntity toMonthlyEntity(TopicLeaderboardEntry entry) {
        TopicLeaderboardMonthlyEntryEntity entity = new TopicLeaderboardMonthlyEntryEntity();
        entity.setEntryId(entry.entryId());
        entity.setTopicId(entry.topicId());
        entity.setUserId(entry.userId());
        entity.setMonth(entry.month());
        entity.setMonthlyXp(entry.monthlyXp());
        entity.setCountry(entry.country());
        entity.setUpdatedAt(entry.updatedAt());
        return entity;
    }
}
