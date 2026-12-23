package com.joutio.leaderboard.domain.model;

import com.joutio.leaderboard.domain.exception.LeaderboardProblems;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.leaderboard.domain.query.LeaderboardRank;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeaderboardValuesTest {

    private static final PlayerIdentifier ALICE = new PlayerIdentifier("alice");
    private static final CountryCode FR = new CountryCode("FR");

    @Test
    void xp_isNeverNegative() {
        assertThrows(LeaderboardProblems.NegativeXpProblem.class, () -> new Xp(-1));
        assertEquals(new Xp(150), new Xp(100).plus(new Xp(50)));
    }

    @Test
    void period_isTheUtcMonthOfAnInstant() {
        LeaderboardPeriod period = LeaderboardPeriod.monthOf(Instant.parse("2026-11-30T23:30:00Z"));

        assertEquals(YearMonth.of(2026, 11), period.month());
        assertTrue(period.monthly());
        assertFalse(LeaderboardPeriod.allTime().monthly());
    }

    @Test
    void scope_givesTheReaderTheirAudience_theWorldForACountryWithoutOne() {
        assertEquals(LeaderboardAudience.world(), LeaderboardScope.WORLD.audienceOf(ALICE, FR));
        assertEquals(LeaderboardAudience.followedBy(ALICE), LeaderboardScope.FOLLOWING.audienceOf(ALICE, FR));
        assertEquals(LeaderboardAudience.of(FR), LeaderboardScope.COUNTRY.audienceOf(ALICE, FR));
        assertEquals(LeaderboardAudience.world(), LeaderboardScope.COUNTRY.audienceOf(ALICE, null));
    }

    @Test
    void consecutiveEntries_areRankedByTheirPosition() {
        LeaderboardEntry first = LeaderboardEntry.empty(new TopicIdentifier("t1"), ALICE);
        LeaderboardEntry second = LeaderboardEntry.empty(new TopicIdentifier("t1"), new PlayerIdentifier("bob"));

        assertEquals(List.of(new LeaderboardRank(first, 21), new LeaderboardRank(second, 22)),
                LeaderboardRank.ranked(List.of(first, second), 21));
    }

    @Test
    void entry_addsTheXpAndTakesTheCurrentCountry() {
        LeaderboardEntry entry = LeaderboardEntry.empty(new TopicIdentifier("t1"), ALICE)
                .after(new Xp(120), FR);

        assertEquals(new Xp(120), entry.xp());
        assertEquals(FR, entry.country());
    }
}
