package com.joutio.leaderboard.application.projection;

import com.joutio.leaderboard.application.port.out.LeaderboardRepositoryPort;
import com.joutio.leaderboard.application.port.out.PlayerCountryRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.identifier.TopicIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.domain.model.LeaderboardPeriod;
import com.joutio.leaderboard.domain.model.Xp;
import com.joutio.leaderboard.domain.query.LeaderboardEntry;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Les classements d'un sujet, depuis toujours et du mois, tirés de l'XP gagnée en duel (un fait par partie et par
 * sujet, les parties contre le bot n'en émettent pas). Le pays du joueur, copié de player dans le même groupe ordonné,
 * sert au filtre « pays ».
 */
@Component
@ProcessingGroup("leaderboard-projection")
public class LeaderboardProjection {

    private final LeaderboardRepositoryPort leaderboards;
    private final PlayerCountryRepositoryPort countries;

    public LeaderboardProjection(LeaderboardRepositoryPort leaderboards, PlayerCountryRepositoryPort countries) {
        this.leaderboards = leaderboards;
        this.countries = countries;
    }

    @EventHandler
    @Transactional
    public void on(TopicProgressEvent.TopicXpAwardedEvent event) {
        TopicIdentifier topicId = new TopicIdentifier(event.topicId().value());
        PlayerIdentifier playerId = new PlayerIdentifier(event.playerId().value());
        Xp gained = new Xp(event.xp().value());
        CountryCode country = countries.find(playerId).orElse(null);
        List<LeaderboardPeriod> periods = List.of(
                LeaderboardPeriod.allTime(),
                LeaderboardPeriod.monthOf(event.awardedAt()));
        for (LeaderboardPeriod period : periods) {
            LeaderboardEntry current = leaderboards.find(topicId, playerId, period)
                    .orElseGet(() -> LeaderboardEntry.empty(topicId, playerId));
            leaderboards.save(current.after(gained, country), period, event.awardedAt());
        }
    }

    @EventHandler
    @Transactional
    public void on(PlayerProfileEvent.PlayerCountryUpdatedEvent event) {
        PlayerIdentifier playerId = new PlayerIdentifier(event.playerId().value());
        CountryCode country = toCountry(event.country());
        if (country == null) {
            countries.delete(playerId);
        } else {
            countries.save(playerId, country);
        }
        leaderboards.updateCountry(playerId, country);
    }

    @ResetHandler
    @Transactional
    public void reset() {
        leaderboards.deleteAll();
        countries.deleteAll();
    }

    private static @Nullable CountryCode toCountry(com.joutio.player.domain.model.@Nullable CountryCode country) {
        if (country == null) {
            return null;
        }
        return new CountryCode(country.value());
    }
}
