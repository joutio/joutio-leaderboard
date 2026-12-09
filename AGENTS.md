# AGENTS.md — joutio-leaderboard

Classements **par sujet** : depuis toujours (XP cumulée dans le sujet) et mensuels (XP du mois, une ligne par mois,
historique conservé). Package `com.joutio.leaderboard`, base `joutio_leaderboard`, port local 8091. Service headless,
sans agrégat : une projection et deux lectures.

Lire : `../../AGENTS.md`, [`docs/backend/`](../../docs/backend/hexagonal.md),
[ADR 0004](../../docs/backend/decisions/0004-modelisation-ddd.md), exposition dans
[`docs/api/sujets.md`](../../docs/api/sujets.md#catalogue-et-fiche-sujet).

## Domaine (ADR 0004)

- Identifiants typés (`PlayerIdentifier`, `TopicIdentifier`) ; value objects `Xp`, `CountryCode`,
  `LeaderboardPeriod` (depuis toujours, ou un mois `YearMonth` en UTC), `LeaderboardScope` (monde, joueurs nommés ou
  pays).
- Records servis (`@QueryModel`) : `LeaderboardEntry(topicId, playerId, xp, country)` et `LeaderboardRank(entry, rank)`.

## Projection (`LeaderboardProjection`, groupe `leaderboard-projection`)

| Source | Écrit |
|---|---|
| `TopicXpAwardedEvent` (progression) | ajoute l'XP (bonus de victoire compris) à l'entrée depuis toujours et à celle du mois de `awardedAt` |
| `PlayerCountryUpdatedEvent` (player) | pays du joueur (`player_country`, ligne supprimée si retiré), recopié sur toutes ses entrées |

- Un seul fait par partie et par sujet, appliqué une fois avec le jeton : aucun journal d'idempotence. Les parties
  contre le bot n'émettent pas de fait.
- Le pays est la seule donnée d'un autre domaine gardée ici (filtre « pays »). Pseudonyme et avatar sont composés par
  le client depuis la ressource `profile`.
- Suppression de compte (`AccountDeletionHandler`) : entrées et pays du joueur, par requêtes dérivées.

## Lectures (`LeaderboardQuery`)

- `GetTopicLeaderboardQuery(topicId, period, scope, page, size)` → `SearchResponse<LeaderboardEntry>`, la meilleure XP
  d'abord, ex aequo départagés par id de joueur.
- `GetTopicRankQuery(topicId, playerId, period, scope)` → `Optional<LeaderboardRank>` : rang par un `COUNT` des entrées
  classées avant, dans le même ordre ; vide hors de la portée ou sans XP sur la période.
- La portée est résolue par le BFF (suivis du lecteur chez player, pays du demandeur).

Contrats consommés : `joutio-player-domain`, `joutio-progression-domain`, `joutio-identity-domain`.

## Commandes

```bash
mvn -q -pl joutio-leaderboard-domain install
mvn -pl joutio-leaderboard-infrastructure test   # Testcontainers PostgreSQL, ArchUnit
```
