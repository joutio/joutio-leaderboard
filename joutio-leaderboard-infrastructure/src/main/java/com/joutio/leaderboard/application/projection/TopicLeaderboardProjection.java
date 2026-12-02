package com.joutio.leaderboard.application.projection;

import com.joutio.leaderboard.domain.model.PlayerIdentity;
import com.joutio.leaderboard.domain.model.TopicLeaderboardEntry;
import com.joutio.leaderboard.domain.model.LeaderboardRules;
import com.joutio.leaderboard.domain.port.out.LeaderboardAwardedGameRepositoryPort;
import com.joutio.leaderboard.domain.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.domain.port.out.PlayerIdentityRepositoryPort;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * TopicLeaderboardProjection — maintient les projections read-only du classement par thème :
 * entrée all-time (XP cumulée) et entrée mensuelle par mois (historique conservé).
 *
 * <p>Consomme {@link TopicProgressChangedEvent} de progression (l'XP de la partie et celle du sujet après elle).
 * Les duels contre bot sont ignorés. Seul le pays du joueur est copié, pour le filtre « pays » (ADR 0002 § 5) ;
 * il est lu <b>en local</b> ({@link PlayerIdentityRepositoryPort}, alimenté par les événements profil). Pseudonyme et
 * avatar sont composés par le client.</p>
 */
@Component
@ProcessingGroup("topic-leaderboard-projection")
public class TopicLeaderboardProjection {

    private static final Logger logger = LoggerFactory.getLogger(TopicLeaderboardProjection.class);

    private final LeaderboardRepositoryPort leaderboardRepositoryPort;
    private final LeaderboardAwardedGameRepositoryPort awardedGameRepositoryPort;
    private final PlayerIdentityRepositoryPort playerIdentityRepositoryPort;

    public TopicLeaderboardProjection(LeaderboardRepositoryPort leaderboardRepositoryPort,
                                      LeaderboardAwardedGameRepositoryPort awardedGameRepositoryPort,
                                      PlayerIdentityRepositoryPort playerIdentityRepositoryPort) {
        this.leaderboardRepositoryPort = leaderboardRepositoryPort;
        this.awardedGameRepositoryPort = awardedGameRepositoryPort;
        this.playerIdentityRepositoryPort = playerIdentityRepositoryPort;
    }

    @EventHandler
    @Transactional
    public void on(TopicProgressChangedEvent event) {
        if (event.botGame()) {
            logger.debug("Duel contre bot non classé: topicId={}, userId={}, gameId={}",
                    event.topicId(), event.userId(), event.gameId());
            return;
        }

        // Idempotence par clé métier (topicId, userId, gameId) : un rejeu ne recompte pas l'XP.
        if (!awardedGameRepositoryPort.record(event.topicId(), event.userId(), event.gameId())) {
            return;
        }

        Optional<PlayerIdentity> identity = resolveIdentity(event.userId());
        String month = LeaderboardRules.monthKey(event.changedAt());

        TopicLeaderboardEntry allTime = leaderboardRepositoryPort
                .findByTopicAndUser(event.topicId(), event.userId())
                .orElseGet(() -> TopicLeaderboardEntry.empty(event.topicId(), event.userId()));
        int totalXp = allTime.totalXp() + event.gameXp();

        leaderboardRepositoryPort.saveAllTime(allTime.toBuilder()
                .totalXp(totalXp)
                .country(identity.map(PlayerIdentity::country).orElse(allTime.country()))
                .updatedAt(event.changedAt())
                .build());

        TopicLeaderboardEntry monthly = leaderboardRepositoryPort
                .findMonthlyByTopicAndUser(event.topicId(), event.userId(), month)
                .orElseGet(() -> TopicLeaderboardEntry.emptyMonthly(event.topicId(), event.userId(), month));

        leaderboardRepositoryPort.saveMonthly(monthly.toBuilder()
                .monthlyXp(monthly.monthlyXp() + event.gameXp())
                .country(identity.map(PlayerIdentity::country).orElse(monthly.country()))
                .updatedAt(event.changedAt())
                .build());

        logger.info("Classement thème projeté: topicId={}, userId={}, +{} XP, total={}, mois={}",
                event.topicId(), event.userId(), event.gameXp(), totalXp, month);
    }

    @EventHandler
    @Transactional
    public void on(PlayerProfileEvent event) {
        leaderboardRepositoryPort.refreshCountry(event.userId(), event.profile().country());

        logger.debug("Pays de classement rafraîchi: userId={}", event.userId());
    }

    private Optional<PlayerIdentity> resolveIdentity(String userId) {
        return playerIdentityRepositoryPort.findById(userId);
    }
}
