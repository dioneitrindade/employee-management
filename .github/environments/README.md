# GitHub Actions environments

The CI workflow runs the Maven build and tests without deployment credentials. The application currently has a Maven build (`pom.xml`) but no Maven Wrapper, Dockerfile, or Docker Compose file in this branch. Therefore this workflow uses the runner's Maven installation and does not attempt to build/publish a container or deploy to an infrastructure target that has not been configured.

## Environments to configure

Create these GitHub Environments in **Settings → Environments** when the corresponding deployment targets are available:

| Environment | Intended use | Protection |
|---|---|---|
| `development` | Development validation or deployment | Restrict branches as appropriate; no production credentials |
| `test` | Automated integration tests against isolated test services | Use disposable, non-production services and credentials |
| `staging` | Pre-production validation/deployment | Require approval if the team needs it; use isolated staging services |
| `production` | Production release/deployment | Required reviewers, protected deployment branches, and production-only secrets |

Creating environment names alone does not configure deployment targets or protection rules. Set those rules in repository settings before adding deployment jobs.

## Variables and secrets

Store only non-sensitive configuration as environment variables. Store credentials as environment secrets and scope each secret to the narrowest environment that needs it. Never add real credentials to workflow YAML, this document, `.env.example`, or logs.

Suggested names, only when a deployment/integration target actually requires them:

- Variables: `APP_PORT`, `POSTGRES_DB`, `KAFKA_BOOTSTRAP_SERVERS`, deployment host/region identifiers.
- Secrets: `SPRING_DATASOURCE_PASSWORD`, registry credentials, deployment tokens, cloud credentials.

Use separate credentials and endpoints for development, test, staging, and production. Never point CI at production databases or brokers.

## Current CI coverage and follow-up

The current CI job runs `mvn clean verify` with Java 17, then uploads Surefire/Failsafe and JaCoCo reports. It does not deploy, publish images, or connect to live PostgreSQL/Kafka services. Add those jobs after the Docker/Compose artifacts, PostgreSQL driver and integration-test configuration, Kafka test strategy, and deployment target are present and validated. Production deployment must consume an already-tested artifact and use the `production` environment's approval rules.
