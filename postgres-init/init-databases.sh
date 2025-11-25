#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE DATABASE storytail_stories;
    GRANT ALL PRIVILEGES ON DATABASE storytail_stories TO storytail;
EOSQL