# Papilio Commerce

Independent modular commerce and financial platform for digital services.

**Status:** foundation only; not suitable for real payments.

## Local development
Requirements: Java 21, Maven 3.9+, Docker Compose.
```sh
docker compose up -d
mvn -f backend/pom.xml verify
mvn -f backend/pom.xml spring-boot:run
```
Health: http://localhost:8080/actuator/health

Database defaults are local-only. Override DB_URL, DB_USER and DB_PASSWORD for other environments. No payment or customer endpoints are implemented yet.

See [architecture](docs/architecture.md) and [PRD](docs/PRD.md).
