package com.joutio.leaderboard.domain.model;

import com.joutio.leaderboard.domain.exception.LeaderboardProblems;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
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
    void scope_filtersByMembersOrCountry() {
        assertTrue(LeaderboardScope.world().includes(ALICE, null));
        assertTrue(LeaderboardScope.membersOf(List.of(ALICE)).includes(ALICE, null));
        assertFalse(LeaderboardScope.membersOf(List.of()).includes(ALICE, FR));
        assertTrue(LeaderboardScope.countryOf(FR).includes(ALICE, FR));
        assertFalse(LeaderboardScope.countryOf(FR).includes(ALICE, null));
    }

    @Test
    void entry_addsTheXpAndTakesTheCurrentCountry() {
        LeaderboardEntry entry = LeaderboardEntry.empty(new TopicIdentifier("t1"), ALICE)
                .after(new Xp(120), FR);

        assertEquals(new Xp(120), entry.xp());
        assertEquals(FR, entry.country());
    }
}
