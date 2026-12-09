package com.joutio.leaderboard.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;

/** Identifiant d'un sujet. Jamais nul ni vide ; sérialisé comme sa valeur. */
public record TopicIdentifier(String value) implements Identifier {

    public TopicIdentifier {
        IdentifierProblems.requireValue(value, TopicIdentifier.class);
    }

    @Override
    public String toString() {
        return value;
    }
}
