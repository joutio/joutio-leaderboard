-- ADR 0004 : le classement se construit depuis TopicXpAwardedEvent (progression) et PlayerCountryUpdatedEvent (player).
-- L'event store change de forme : la base repart de zéro, les read models sont vidés et rejoués.

TRUNCATE public.topic_leaderboard_entry,
    public.topic_leaderboard_monthly_entry;

-- Un seul fait par partie et par sujet, appliqué une fois avec le jeton : le journal d'idempotence n'a plus d'objet.
DROP TABLE public.topic_leaderboard_awarded_game;

ALTER TABLE public.topic_leaderboard_entry RENAME COLUMN user_id TO player_id;
ALTER TABLE public.topic_leaderboard_entry RENAME COLUMN total_xp TO xp;
ALTER TABLE public.topic_leaderboard_monthly_entry RENAME COLUMN user_id TO player_id;
ALTER TABLE public.topic_leaderboard_monthly_entry RENAME COLUMN monthly_xp TO xp;
CREATE INDEX idx_topic_lb_player ON public.topic_leaderboard_entry (player_id);
CREATE INDEX idx_topic_lb_monthly_player ON public.topic_leaderboard_monthly_entry (player_id);

-- Pays des joueurs : une ligne par joueur qui en a déclaré un.
DROP TABLE public.player_identity_entry;
CREATE TABLE public.player_country (
    player_id character varying(255) PRIMARY KEY,
    country character varying(60) NOT NULL
);
COMMENT ON TABLE public.player_country IS 'Pays du joueur, copié de PlayerCountryUpdatedEvent ; seule donnée d''un autre domaine gardée ici';
