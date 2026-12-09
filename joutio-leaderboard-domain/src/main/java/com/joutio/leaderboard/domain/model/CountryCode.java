package com.joutio.leaderboard.domain.model;

import com.joutio.leaderboard.domain.exception.LeaderboardProblems;
import org.jmolecules.ddd.types.ValueObject;

/** Le pays d'un joueur (code ISO), copié de player pour le filtre « pays ». */
public record CountryCode(String value) implements ValueObject {

    public CountryCode {
        if (value == null || value.isBlank()) {
            throw new LeaderboardProblems.EmptyCountryProblem();
        }
    }
}
