package com.joutio.leaderboard.domain.model;

import com.joutio.leaderboard.domain.exception.LeaderboardProblems;
import org.jmolecules.ddd.types.ValueObject;

/** L'XP d'un joueur dans un classement, jamais négative. */
public record Xp(int value) implements ValueObject, Comparable<Xp> {

    public Xp {
        if (value < 0) {
            throw new LeaderboardProblems.NegativeXpProblem(value);
        }
    }

    public static Xp none() {
        return new Xp(0);
    }

    public Xp plus(Xp gained) {
        return new Xp(value + gained.value);
    }

    @Override
    public int compareTo(Xp other) {
        return Integer.compare(value, other.value);
    }
}
