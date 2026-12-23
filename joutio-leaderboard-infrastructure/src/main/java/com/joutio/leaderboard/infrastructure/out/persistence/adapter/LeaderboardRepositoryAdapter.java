package com.joutio.leaderboard.infrastructure.out.persistence.adapter;

import com.joutio.leaderboard.application.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.domain.model.LeaderboardAudience;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.Xp;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.leaderboard.domain.query.LeaderboardRank;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.AllTimeLeaderboardJpaEntity;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.LeaderboardRow;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.MonthlyLeaderboardJpaEntity;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.PlayerFollowJpaEntity;
import com.joutio.leaderboard.infrastructure.out.persistence.repository.AllTimeLeaderboardJpaRepository;
import com.joutio.leaderboard.infrastructure.out.persistence.repository.MonthlyLeaderboardJpaRepository;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Les deux tables de classement : depuis toujours et par mois. Ordre : la meilleure XP d'abord, ex aequo départagés
 * par id de joueur ; le rang du lecteur compte les entrées de son audience classées avant lui, dans ce même ordre. La
 * portée « Suivis » lit la copie des suivis ({@code player_follow}) en sous-requête.
 */
@Component
@SecondaryAdapter
public class LeaderboardRepositoryAdapter implements LeaderboardRepositoryPort {

    private static final Sort RANKING = Sort.by(Sort.Order.desc("xp"), Sort.Order.asc("playerId"));

    private final AllTimeLeaderboardJpaRepository allTime;
    private final MonthlyLeaderboardJpaRepository monthly;

    public LeaderboardRepositoryAdapter(AllTimeLeaderboardJpaRepository allTime,
                                        MonthlyLeaderboardJpaRepository monthly) {
        this.allTime = allTime;
        this.monthly = monthly;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LeaderboardEntry> find(TopicIdentifier topicId, PlayerIdentifier playerId, LeaderboardPeriod period) {
        String entryId = entryId(topicId, playerId, period);
        if (period.monthly()) {
            return monthly.findById(entryId).map(LeaderboardRepositoryAdapter::toEntry);
        }
        return allTime.findById(entryId).map(LeaderboardRepositoryAdapter::toEntry);
    }

    @Override
    @Transactional
    public void save(LeaderboardEntry entry, LeaderboardPeriod period, Instant updatedAt) {
        if (period.monthly()) {
            MonthlyLeaderboardJpaEntity row = new MonthlyLeaderboardJpaEntity();
            row.setMonth(period.month().toString());
            fill(row, entry, period, updatedAt);
            monthly.save(row);
            return;
        }
        AllTimeLeaderboardJpaEntity row = new AllTimeLeaderboardJpaEntity();
        fill(row, entry, period, updatedAt);
        allTime.save(row);
    }

    @Override
    @Transactional(readOnly = true)
    public SearchResponse<LeaderboardEntry> page(TopicIdentifier topicId,
                                                 LeaderboardPeriod period,
                                                 LeaderboardAudience audience,
                                                 int page,
                                                 int size) {
        PageRequest request = PageRequest.of(page, size, RANKING);
        if (period.monthly()) {
            return toResponse(monthly.findAll(this.<MonthlyLeaderboardJpaEntity>inAudience(topicId, period, audience), request));
        }
        return toResponse(allTime.findAll(this.<AllTimeLeaderboardJpaEntity>inAudience(topicId, period, audience), request));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LeaderboardRank> rankOf(TopicIdentifier topicId,
                                            PlayerIdentifier readerId,
                                            LeaderboardPeriod period,
                                            LeaderboardAudience audience) {
        Optional<LeaderboardEntry> found = find(topicId, readerId, period);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        LeaderboardEntry entry = found.get();
        long before;
        if (period.monthly()) {
            before = monthly.count(this.<MonthlyLeaderboardJpaEntity>rankedBefore(topicId, period, audience, entry));
        } else {
            before = allTime.count(this.<AllTimeLeaderboardJpaEntity>rankedBefore(topicId, period, audience, entry));
        }
        return Optional.of(new LeaderboardRank(entry, Math.toIntExact(before) + 1));
    }

    @Override
    @Transactional
    public void updateCountry(PlayerIdentifier playerId, @Nullable CountryCode country) {
        String value = null;
        if (country != null) {
            value = country.value();
        }
        for (AllTimeLeaderboardJpaEntity row : allTime.findByPlayerId(playerId.value())) {
            row.setCountry(value);
        }
        for (MonthlyLeaderboardJpaEntity row : monthly.findByPlayerId(playerId.value())) {
            row.setCountry(value);
        }
    }

    @Override
    @Transactional
    public void deleteByPlayer(PlayerIdentifier playerId) {
        allTime.deleteByPlayerId(playerId.value());
        monthly.deleteByPlayerId(playerId.value());
    }

    @Override
    @Transactional
    public void deleteAll() {
        allTime.deleteAll();
        monthly.deleteAll();
    }

    private <T> Specification<T> inAudience(TopicIdentifier topicId, LeaderboardPeriod period,
                                            LeaderboardAudience audience) {
        return (root, query, criteria) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteria.equal(root.get("topicId"), topicId.value()));
            if (period.monthly()) {
                predicates.add(criteria.equal(root.get("month"), period.month().toString()));
            }
            if (audience.followerId() != null) {
                String readerId = audience.followerId().value();
                Subquery<String> followed = query.subquery(String.class);
                Root<PlayerFollowJpaEntity> follow = followed.from(PlayerFollowJpaEntity.class);
                followed.select(follow.get("followedId"))
                        .where(criteria.equal(follow.get("followerId"), readerId));
                predicates.add(criteria.or(
                        criteria.equal(root.get("playerId"), readerId),
                        root.get("playerId").in(followed)));
            } else if (audience.country() != null) {
                predicates.add(criteria.equal(root.get("country"), audience.country().value()));
            }
            return criteria.and(predicates.toArray(Predicate[]::new));
        };
    }

    private <T> Specification<T> rankedBefore(TopicIdentifier topicId,
                                              LeaderboardPeriod period,
                                              LeaderboardAudience audience,
                                              LeaderboardEntry entry) {
        int xp = entry.xp().value();
        String playerId = entry.playerId().value();
        Specification<T> ahead = (root, query, criteria) -> criteria.or(
                criteria.greaterThan(root.get("xp"), xp),
                criteria.and(
                        criteria.equal(root.get("xp"), xp),
                        criteria.lessThan(root.get("playerId"), playerId)));
        return this.<T>inAudience(topicId, period, audience).and(ahead);
    }

    private static void fill(LeaderboardRow row, LeaderboardEntry entry, LeaderboardPeriod period, Instant updatedAt) {
        row.setEntryId(entryId(entry.topicId(), entry.playerId(), period));
        row.setTopicId(entry.topicId().value());
        row.setPlayerId(entry.playerId().value());
        row.setXp(entry.xp().value());
        if (entry.country() != null) {
            row.setCountry(entry.country().value());
        }
        row.setUpdatedAt(updatedAt);
    }

    private static String entryId(TopicIdentifier topicId, PlayerIdentifier playerId, LeaderboardPeriod period) {
        String entryId = topicId.value() + "::" + playerId.value();
        if (period.monthly()) {
            return entryId + "::" + period.month();
        }
        return entryId;
    }

    private static LeaderboardEntry toEntry(LeaderboardRow row) {
        CountryCode country = null;
        if (row.getCountry() != null) {
            country = new CountryCode(row.getCountry());
        }
        return new LeaderboardEntry(
                new TopicIdentifier(row.getTopicId()),
                new PlayerIdentifier(row.getPlayerId()),
                new Xp(row.getXp()),
                country);
    }

    private static <T extends LeaderboardRow> SearchResponse<LeaderboardEntry> toResponse(Page<T> page) {
        List<LeaderboardEntry> content = new ArrayList<>();
        for (T row : page.getContent()) {
            content.add(toEntry(row));
        }
        return new SearchResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                List.of(),
                page.isFirst(),
                page.isLast(),
                page.isEmpty());
    }
}
