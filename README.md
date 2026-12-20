# Running with Docker

## Prerequisites
- Docker and Docker Compose
- JDK 17 and Maven (if building `target/*.jar` locally before Docker build)

## Configuration
1. Copy `.env.template` to `.env`:
   ```bash
   cp .env.template .env
   ```
2. Fill in the variables in `.env` with your own values (do not commit `.env` to Git):
    - `MYSQLDB_DATABASE` — database name (for example, `app_db`)
    - `MYSQLDB_USER` — database user (for example, `app_user`)
    - `MYSQLDB_PASSWORD` — strong database password (for example, `change_me`)
    - `MYSQLDB_LOCAL_PORT` / `MYSQLDB_DOCKER_PORT` — MySQL ports (for example, `3306`)
    - `SPRING_LOCAL_PORT` / `SPRING_DOCKER_PORT` — application ports (for example, `8080`)
    - `JWT_SECRET` — secret key for signing JWT tokens (for example, `replace_with_long_random_secret`)

## Run
```bash
docker compose up --build
```