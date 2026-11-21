# Deploying the backend

This repository currently contains the Spring Boot API only; it does not contain
the Angular frontend. The Compose setup runs the API, PostgreSQL, and Caddy.
PostgreSQL is on the private Compose network and has no published host port.
Caddy obtains and renews HTTPS certificates automatically for the API domain.

## Run locally with Docker Compose

1. Copy `.env.example` to `.env`.
2. Set `API_DOMAIN` to a domain you control, `POSTGRES_PASSWORD` to a unique
   password, and `JWT_SECRET` to a random value of at least 32 characters. For
   example, generate the JWT secret with `openssl rand -hex 32`.
3. Point the domain's DNS A record to the machine's public IPv4 address. Allow
   inbound TCP ports 80 and 443 (and UDP 443 for HTTP/3).
4. Set `CORS_ALLOWED_ORIGIN` to the exact origin serving the frontend, including
   scheme and port if applicable. For local API-only checks, the default is
   `http://localhost:4200`.
5. Run `docker compose up --build -d`, then inspect startup with
   `docker compose logs -f api caddy`.

The API is available at `https://<API_DOMAIN>`. The first Caddy startup may take
a short time to obtain a certificate. Do not start Caddy with the example
domain: use a real domain whose DNS already points to the server.

On a VPS, install Docker Compose, configure the provider firewall for SSH
(restricted to your IP where possible), TCP 80/443, and UDP 443 if desired.
Keep SSH access protected with a key. Then copy the repository and a privately
configured `.env` to the server; do not commit `.env` or paste its values into
logs or tickets. `docker compose down` preserves the database volume;
`docker compose down -v` deletes it.

## Important before relying on it in production

- Configure regular off-server backups of the `postgres_data` volume and test
  restoring them.
- Hibernate schema updates are retained for compatibility with the current
  project configuration. Add and test a database migration strategy before
  relying on schema changes in production.
- The frontend must be deployed separately (or added to this Compose setup),
  and configured to call the API domain over HTTPS.
- Keep the `.env` file private and use unique production credentials. Rotating
  `JWT_SECRET` invalidates existing tokens.
