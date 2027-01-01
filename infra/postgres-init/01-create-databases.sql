-- Postgres init script: create per-service databases (PLAN.md §4: one database per service).
-- This runs once when the postgres container first initializes (empty volume).
-- Idempotent: safe to run multiple times.

-- Identity service database (P1-1)
SELECT 'CREATE DATABASE identity WITH OWNER = ttga TEMPLATE template0 ENCODING ''UTF8'''
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'identity')\gexec
