# Employee Management

## Observabilidade

O projeto expõe Spring Boot Actuator nos seguintes endpoints:

- `/actuator/health`
- `/actuator/health/liveness`
- `/actuator/health/readiness`
- `/actuator/info`
- `/actuator/metrics`
- `/actuator/prometheus`

Os endpoints sensíveis não são expostos por padrão. Logs da aplicação devem seguir o padrão definido pela skill `.github/skills/create-endpoints-openapi/SKILL.md`.
