package com.joutio.leaderboard.domain.exception;

import com.joutio.microservice.core.domain.exception.BaseProblem;
import com.joutio.microservice.core.domain.exception.ProblemCategory;

import java.util.Map;

/** Les valeurs invalides du classement. */
public final class LeaderboardProblems {

    private LeaderboardProblems() {
    }

    public static class NegativeXpProblem extends BaseProblem {
        public NegativeXpProblem(int value) {
            super(
                    "urn:joutio:leaderboard:negativeXp",
                    ProblemCategory.VALIDATION,
                    "Negative XP",
                    "Leaderboard XP is never negative",
                    Map.of("value", value));
        }
    }

    public static class EmptyCountryProblem extends BaseProblem {
        public EmptyCountryProblem() {
            super(
                    "urn:joutio:leaderboard:emptyCountry",
                    ProblemCategory.VALIDATION,
                    "Empty country",
                    "A country code is never empty",
                    Map.of());
        }
    }
}
