# AGENTS.md — joutio-leaderboard

Classements **par sujet** : depuis toujours (XP cumulée dans le sujet) et mensuels (XP du mois,
une ligne par mois, historique conservé). Package `com.joutio.leaderboard`, base
`joutio_leaderboard`, port local 8091. Service headless, sans agrégat : projections seulement.

Lire : `../../AGENTS.md`, [`docs/backend/`](../../docs/backend/hexagonal.md), exposition dans
[`docs/api/sujets.md`](../../docs/api/sujets.md#catalogue-et-fiche-sujet).

## Projections

| Projection | Source | Écrit |
|---|---|---|
| `TopicLeaderboardProjection` | `TopicProgressChangedEvent` (progression) | entrée depuis toujours et entrée du mois ; idempotence par `(topicId, userId, gameId)` (`topic_leaderboard_awarded_game`) |
| `PlayerIdentityProjection` | `PlayerProfileEvent` (player), seulement si le pays change | pays du joueur (`player_identity_entry`), copié sur ses entrées |

- Les entraînements bot (`TopicProgressChangedEvent.botGame`) sont **ignorés**.
- Le pays est la seule donnée d'un autre domaine gardée ici : il sert au filtre « pays » du classement (exception de
  l'[ADR 0002 § 5](../../docs/backend/decisions/0002-vues-servies-bff-passerelle.md)). Pseudonyme et avatar ne sont
  pas copiés : le client les compose depuis la ressource `profile`.
- Aucune requête inter-service dans une projection : le pays est matérialisé localement (anti-pattern 3).

## Lectures fournies (`LeaderboardQuery`)

- `TopByTopicQuery(topicId, monthly, month, page, size, memberIds, country)` → `LeaderboardPage` : ids, XP et pays
  (`month` = `YYYY-MM`, `null` = mois courant).
- `GetTopicRankQuery` : rang au-delà du top 100 par un `COUNT` (départage par `userId`, comme
  l'ordre de la page).
- Portées :
  - `world` ;
  - `following` : `LeaderboardFollowingPort` → `GetFollowsQuery` de player (200 premiers suivis), exception admise :
    requête distribuée dans un handler de requête ;
  - `country` : pays du demandeur lu dans le read model local, sans filtre si inconnu.

Contrats consommés : `joutio-player-domain`, `joutio-progression-domain`.

## Commandes

```bash
mvn -q -pl joutio-leaderboard-domain test
mvn -pl joutio-leaderboard-infrastructure test
```
