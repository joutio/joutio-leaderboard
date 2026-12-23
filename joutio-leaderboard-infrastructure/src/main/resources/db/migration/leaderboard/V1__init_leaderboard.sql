-- Schéma de joutio-leaderboard : migrations compressées à la remise à zéro de la prod (2026-12-23).
-- Tables Axon (V0) fournies par le SDK. Une évolution ajoute une migration V2, V3…

CREATE TABLE player_country (
    player_id character varying(255) NOT NULL,
    country character varying(60) NOT NULL
);

CREATE TABLE player_follow (
    follower_id character varying(255) NOT NULL,
    followed_id character varying(255) NOT NULL
);

CREATE TABLE topic_leaderboard_entry (
    entry_id character varying(520) NOT NULL,
    topic_id character varying(255) NOT NULL,
    player_id character varying(255) NOT NULL,
    xp integer DEFAULT 0 NOT NULL,
    country character varying(60),
    updated_at timestamp without time zone NOT NULL
);

CREATE TABLE topic_leaderboard_monthly_entry (
    entry_id character varying(550) NOT NULL,
    topic_id character varying(255) NOT NULL,
    player_id character varying(255) NOT NULL,
    month character varying(7) NOT NULL,
    xp integer DEFAULT 0 NOT NULL,
    country character varying(60),
    updated_at timestamp without time zone NOT NULL
);

ALTER TABLE player_country
    ADD CONSTRAINT player_country_pkey PRIMARY KEY (player_id);

ALTER TABLE player_follow
    ADD CONSTRAINT player_follow_pkey PRIMARY KEY (follower_id, followed_id);

ALTER TABLE topic_leaderboard_entry
    ADD CONSTRAINT topic_leaderboard_entry_pkey PRIMARY KEY (entry_id);

ALTER TABLE topic_leaderboard_monthly_entry
    ADD CONSTRAINT topic_leaderboard_monthly_entry_pkey PRIMARY KEY (entry_id);

ALTER TABLE topic_leaderboard_monthly_entry
    ADD CONSTRAINT uq_topic_leaderboard_monthly_user UNIQUE (topic_id, player_id, month);

ALTER TABLE topic_leaderboard_entry
    ADD CONSTRAINT uq_topic_leaderboard_user UNIQUE (topic_id, player_id);

CREATE INDEX idx_player_follow_followed ON player_follow USING btree (followed_id);

CREATE INDEX idx_topic_lb_all_time ON topic_leaderboard_entry USING btree (topic_id, xp DESC);

CREATE INDEX idx_topic_lb_country ON topic_leaderboard_entry USING btree (topic_id, country, xp DESC);

CREATE INDEX idx_topic_lb_monthly_country ON topic_leaderboard_monthly_entry USING btree (topic_id, month, country, xp DESC);

CREATE INDEX idx_topic_lb_monthly_player ON topic_leaderboard_monthly_entry USING btree (player_id);

CREATE INDEX idx_topic_lb_monthly_xp ON topic_leaderboard_monthly_entry USING btree (topic_id, month, xp DESC);

CREATE INDEX idx_topic_lb_player ON topic_leaderboard_entry USING btree (player_id);
