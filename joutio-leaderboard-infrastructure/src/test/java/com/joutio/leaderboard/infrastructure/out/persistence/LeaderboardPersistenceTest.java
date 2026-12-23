package com.joutio.leaderboard.infrastructure.out.persistence;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.domain.model.LeaderboardAudience;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.Xp;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.leaderboard.domain.query.LeaderboardRank;
import com.joutio.leaderboard.infrastructure.out.persistence.adapter.LeaderboardRepositoryAdapter;
import com.joutio.leaderboard.infrastructure.out.persistence.adapter.PlayerCountryRepositoryAdapter;
import com.joutio.leaderboard.infrastructure.out.persistence.adapter.PlayerFollowRepositoryAdapter;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.PlayerCountryJpaEntity;
import com.joutio.leaderboard.infrastructure.out.persistence.repository.PlayerCountryJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Les adaptateurs sur le vrai schéma : mapping validé par Hibernate, page, rang et portées. */
@Testcontainers
@DataJpaTest(properties = {
        "spring.flyway.locations=classpath:db/migration/leaderboard",
        "spring.jpa.hibernate.ddl-auto=validate"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = LeaderboardPersistenceTest.Persistence.class)
class LeaderboardPersistenceTest {

    @Configuration
    @EntityScan(basePackageClasses = PlayerCountryJpaEntity.class)
    @EnableJpaRepositories(basePackageClasses = PlayerCountryJpaRepository.class)
    @Import({LeaderboardRepositoryAdapter.class, PlayerCountryRepositoryAdapter.class,
            PlayerFollowRepositoryAdapter.class})
    static class Persistence {
    }

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");
    private static final PlayerIdentifier ALICE = new PlayerIdentifier("alice");
    private static final PlayerIdentifier BOB = new PlayerIdentifier("bob");
    private static final PlayerIdentifier CAROL = new PlayerIdentifier("carol");
    private static final CountryCode FR = new CountryCode("FR");
    private static final LeaderboardPeriod DECEMBER = LeaderboardPeriod.of(YearMonth.of(2026, 12));

    @Autowired
    private PlayerFollowRepositoryAdapter follows;
    @Autowired
    private LeaderboardRepositoryAdapter leaderboards;
    @Autowired
    private PlayerCountryRepositoryAdapter countries;

    private void save(PlayerIdentifier player, int xp, CountryCode country, LeaderboardPeriod period) {
        leaderboards.save(new LeaderboardEntry(TOPIC, player, new Xp(xp), country), period, AT);
    }

    @Test
    void page_ranksByXpThenPlayer_withinTheScope() {
        save(ALICE, 100, FR, LeaderboardPeriod.allTime());
        save(BOB, 300, null, LeaderboardPeriod.allTime());
        save(CAROL, 100, FR, LeaderboardPeriod.allTime());
        save(ALICE, 40, FR, DECEMBER);

        List<LeaderboardEntry> world = leaderboards
                .page(TOPIC, LeaderboardPeriod.allTime(), LeaderboardAudience.world(), 0, 10).content();
        assertThat(world).extracting(LeaderboardEntry::playerId).containsExactly(BOB, ALICE, CAROL);

        List<LeaderboardEntry> france = leaderboards
                .page(TOPIC, LeaderboardPeriod.allTime(), LeaderboardAudience.of(FR), 0, 10).content();
        assertThat(france).extracting(LeaderboardEntry::playerId).containsExactly(ALICE, CAROL);

        assertThat(leaderboards.page(TOPIC, DECEMBER, LeaderboardAudience.world(), 0, 10).content())
                .containsExactly(new LeaderboardEntry(TOPIC, ALICE, new Xp(40), FR));
    }

    @Test
    void rank_countsTheEntriesAhead_inTheSameOrder() {
        save(ALICE, 100, FR, LeaderboardPeriod.allTime());
        save(BOB, 300, null, LeaderboardPeriod.allTime());
        save(CAROL, 100, FR, LeaderboardPeriod.allTime());

        assertThat(leaderboards.rankOf(TOPIC, CAROL, LeaderboardPeriod.allTime(), LeaderboardAudience.world()))
                .map(LeaderboardRank::rank).contains(3);
        assertThat(leaderboards.rankOf(TOPIC, CAROL, LeaderboardPeriod.allTime(), LeaderboardAudience.of(FR)))
                .map(LeaderboardRank::rank).contains(2);
        follows.save(ALICE, CAROL);
        assertThat(leaderboards.page(TOPIC, LeaderboardPeriod.allTime(), LeaderboardAudience.followedBy(ALICE), 0, 10)
                .content()).extracting(LeaderboardEntry::playerId).containsExactlyInAnyOrder(ALICE, CAROL);
    }

    @Test
    void country_isSpreadToEveryEntry_andAPlayerIsDeleted() {
        save(ALICE, 100, null, LeaderboardPeriod.allTime());
        save(ALICE, 40, null, DECEMBER);
        countries.save(ALICE, FR);

        leaderboards.updateCountry(ALICE, FR);

        assertThat(countries.find(ALICE)).contains(FR);
        assertThat(leaderboards.find(TOPIC, ALICE, DECEMBER)).map(LeaderboardEntry::country).contains(FR);

        leaderboards.deleteByPlayer(ALICE);

        assertThat(leaderboards.find(TOPIC, ALICE, LeaderboardPeriod.allTime())).isEmpty();
        assertThat(leaderboards.find(TOPIC, ALICE, DECEMBER)).isEmpty();
    }
}
