# Papilio Commerce

Independent modular commerce and financial platform for digital services.

**Status:** foundation only; not suitable for real payments.

## Local development
Requirements: Java 21, Maven 3.9+, Docker Compose.
```sh
docker compose up -d --wait
mvn -f backend/pom.xml verify
mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=local
```
Health: http://localhost:8080/actuator/health

The local profile binds to loopback and supplies a development-only password. Outside that profile DB_PASSWORD is required; configure DB_URL and DB_USER as appropriate. If overriding the Compose password, export DB_PASSWORD in the shell before running both Compose and Maven. Changing the password does not reinitialize an existing database volume.

No payment or customer endpoints are implemented yet.

See [architecture](docs/architecture.md) and [PRD](docs/PRD.md).
