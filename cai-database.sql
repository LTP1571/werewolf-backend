\set ON_ERROR_STOP on
SELECT 'CREATE DATABASE werewolf ENCODING ''UTF8'' TEMPLATE template0'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'werewolf') \gexec
\connect werewolf
\ir schema.sql
