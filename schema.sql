-- Bảng cho database werewolf. Chạy nhiều lần được, không xoá gì.
CREATE SEQUENCE IF NOT EXISTS faction_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS game_role_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE IF NOT EXISTS faction (
    id   BIGINT       NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL CONSTRAINT faction_name_not_blank CHECK (trim(name) <> '')
);

CREATE TABLE IF NOT EXISTS game_role (
    id         BIGINT       NOT NULL PRIMARY KEY,
    name       VARCHAR(255) NOT NULL CONSTRAINT game_role_name_not_blank CHECK (trim(name) <> ''),
    faction_id BIGINT       NOT NULL REFERENCES faction (id)
);
