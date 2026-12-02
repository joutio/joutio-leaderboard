package com.joutio.leaderboard.domain.model;

/**
 * Pays d'un joueur, copié depuis les événements du profil : le seul champ d'un autre domaine que garde le classement,
 * pour filtrer « pays » (exception de l'ADR 0002 § 5). Pseudonyme et avatar sont composés par le client.
 */
public record PlayerIdentity(
        String userId,
        String country
) {
}
