# AGENTS.md — joutio-leaderboard

Classements **par sujet** : depuis toujours (XP cumulée dans le sujet) et mensuels (XP du mois, une ligne par mois,
historique conservé). Package `com.joutio.leaderboard`, base `joutio_leaderboard`, port local 8091. Service headless,
sans agrégat : deux projections et deux lectures.

Lire : `../../AGENTS.md`, [`docs/backend/`](../../docs/backend/hexagonal.md),
[ADR 0004](../../docs/backend/decisions/0004-modelisation-ddd.md), exposition dans
[`docs/api/ecrans.md`](../../docs/api/ecrans.md#sujets) (Tous les classements, fiche d'un sujet).

## Domaine (ADR 0004)

- Identifiants typés (`PlayerIdentifier`, `TopicIdentifier`) ; value objects `Xp`, `CountryCode`,
  `LeaderboardPeriod` (depuis toujours, ou un mois `YearMonth` en UTC), `LeaderboardScope` (`WORLD`, `FOLLOWING`,
  `COUNTRY`, demandée par le lecteur) et `LeaderboardAudience` (les joueurs rangés : tous, le lecteur et ceux qu'il
  suit, ou un pays). `LeaderboardScope.audienceOf(lecteur, pays du lecteur)` porte la règle : « Pays » sans pays
  déclaré range le monde. Le lecteur appartient toujours à sa propre audience.
- Records servis (`@QueryModel`) : `LeaderboardEntry(topicId, playerId, xp, country)` et `LeaderboardRank(entry, rank)`
  (`LeaderboardRank.ranked` : l'ordre étant total, le rang d'une ligne est sa position).

## Projection (`LeaderboardProjection`, groupe `leaderboard-projection`)

| Source | Écrit |
|---|---|
| `TopicXpAwardedEvent` (progression) | ajoute l'XP (bonus de victoire compris) à l'entrée depuis toujours et à celle du mois de `awardedAt` |
| `PlayerCountryUpdatedEvent` (player) | pays du joueur (`player_country`, ligne supprimée si retiré), recopié sur toutes ses entrées |

- Un seul fait par partie et par sujet, appliqué une fois avec le jeton : aucun journal d'idempotence. Les parties
  contre le bot n'émettent pas de fait.
- `PlayerFollowProjection` (groupe `leaderboard-follow-projection`, rejouable) : `PlayerFollowedEvent` et
  `PlayerUnfollowedEvent` (player) tiennent `player_follow`, les suivis en cours (portée « Suivis »).
- Pays et suivis sont les seules données d'un autre domaine gardées ici. Pseudonyme et avatar sont composés par
  le client depuis la ressource `profile`.
- Suppression de compte (`AccountDeletionHandler`) : entrées, pays et suivis du joueur (dans les deux sens), par
  requêtes dérivées.

## Lectures (`LeaderboardQuery`)

- `GetTopicLeaderboardQuery(topicId, period, scope, readerId, page, size)` → `SearchResponse<LeaderboardRank>`, la
  meilleure XP d'abord, ex aequo départagés par id de joueur, chaque ligne avec son rang.
- `GetTopicRankQuery(topicId, readerId, period, scope)` → `Optional<LeaderboardRank>` : rang du lecteur par un `COUNT`
  des entrées de son audience classées avant, dans le même ordre ; vide sans XP sur la période.
- La portée est jugée ici : le handler lit le pays du lecteur (`player_country`) ; « Suivis » lit `player_follow` en
  sous-requête (aucun plafond). Migration `V3` : `player_follow`.

Contrats consommés : `joutio-player-domain`, `joutio-progression-domain`, `joutio-identity-domain`.

## Commandes

```bash
mvn -q -pl joutio-leaderboard-domain install
mvn -pl joutio-leaderboard-infrastructure test   # Testcontainers PostgreSQL, ArchUnit
```
