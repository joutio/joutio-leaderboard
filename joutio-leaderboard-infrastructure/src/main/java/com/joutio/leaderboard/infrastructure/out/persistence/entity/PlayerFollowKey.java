package com.joutio.leaderboard.infrastructure.out.persistence.entity;

import java.io.Serializable;

/** Clé d'un suivi : le suiveur et le suivi. */
public record PlayerFollowKey(String followerId, String followedId) implements Serializable {
}
