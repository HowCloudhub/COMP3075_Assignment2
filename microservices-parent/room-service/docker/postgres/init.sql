-- Must match SPRING_DATASOURCE_USERNAME / SPRING_DATASOURCE_PASSWORD in compose.yaml
CREATE USER room_user WITH PASSWORD 'room_password';

-- Postgres 15+ no longer lets ordinary users CREATE in the public schema.
-- Making room_user the database owner also makes it owner of the public schema
-- (via pg_database_owner), so Flyway can create its history table and our tables.
CREATE DATABASE room_service OWNER TO room_user;