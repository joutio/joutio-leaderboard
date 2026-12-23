package com.joutio.leaderboard.infrastructure.out.persistence.adapter;

import com.joutio.leaderboard.application.port.out.PlayerCountryRepositoryPort;
import com.joutio.leaderboard.domain.identifier.PlayerIdentifier;
import com.joutio.leaderboard.domain.model.CountryCode;
import com.joutio.leaderboard.infrastructure.out.persistence.entity.PlayerCountryJpaEntity;
import com.joutio.leaderboard.infrastructure.out.persistence.repository.PlayerCountryJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@SecondaryAdapter
public class PlayerCountryRepositoryAdapter implements PlayerCountryRepositoryPort {

    private final PlayerCountryJpaRepository countries;

    public PlayerCountryRepositoryAdapter(PlayerCountryJpaRepository countries) {
        this.countries = countries;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CountryCode> find(PlayerIdentifier playerId) {
        return countries.findById(playerId.value()).map(row -> new CountryCode(row.getCountry()));
    }

    @Override
    @Transactional
    public void save(PlayerIdentifier playerId, CountryCode country) {
        PlayerCountryJpaEntity row = new PlayerCountryJpaEntity();
        row.setPlayerId(playerId.value());
        row.setCountry(country.value());
        countries.save(row);
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        countries.deleteById(playerId.value());
    }

    @Override
    @Transactional
    public void deleteAll() {
        countries.deleteAll();
    }
}
