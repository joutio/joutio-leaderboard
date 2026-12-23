package com.joutio.leaderboard.application.port.out;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.Optional;

/** Copie locale du pays des joueurs (player), seule donnée d'un autre domaine gardée ici. */
@SecondaryPort
public interface PlayerCountryRepositoryPort {

    Optional<CountryCode> find(PlayerIdentifier playerId);

    void save(PlayerIdentifier playerId, CountryCode country);

    void delete(PlayerIdentifier playerId);

    void deleteAll();
}
