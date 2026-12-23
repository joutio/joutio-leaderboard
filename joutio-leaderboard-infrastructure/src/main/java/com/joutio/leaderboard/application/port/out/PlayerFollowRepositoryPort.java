package com.joutio.leaderboard.application.port.out;

import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/** Copie locale des suivis en cours (player), pour la portée « Suivis ». */
@SecondaryPort
public interface PlayerFollowRepositoryPort {

    void save(PlayerIdentifier followerId, PlayerIdentifier followedId);

    void delete(PlayerIdentifier followerId, PlayerIdentifier followedId);

    /** Les suivis du joueur et ceux qui le visent. */
    void deleteByPlayer(PlayerIdentifier playerId);

    void deleteAll();
}
