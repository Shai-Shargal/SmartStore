-- sql/create_db.sql
-- Run once per environment:
--   psql -U postgres -f sql/create_db.sql

\c postgres

DROP DATABASE IF EXISTS smartstore;
CREATE DATABASE smartstore;

DROP DATABASE IF EXISTS smartstore_test;
CREATE DATABASE smartstore_test;

-- ============================================================
-- Apply schema to both databases
-- ============================================================
\c smartstore
\i sql/schema.sql

\c smartstore_test
\i sql/schema.sql
