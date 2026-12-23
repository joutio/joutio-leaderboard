package com.joutio.leaderboard.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant d'un joueur classé. Jamais nul ni vide ; sérialisé comme sa valeur. */
public record PlayerIdentifier(String value) implements Identifier {

    public PlayerIdentifier {
        IdentifierProblems.requireValue(value, PlayerIdentifier.class);
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
