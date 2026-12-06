---
name: create-endpoints-openapi
description: Cria endpoints REST no Employee Management a partir de openapi.yaml, preservando arquitetura hexagonal, SOLID, logs estruturados e observabilidade via Actuator.
---

# Skill: criação de endpoints OpenAPI

Use esta skill para implementar ou revisar endpoints REST definidos em `openapi.yaml`.

## Entrada obrigatória

Antes da implementação, leia:

- `openapi.yaml`
- `pom.xml`
- `src/main/resources/application.properties`
- `domain/model`
- `application/port/in`
- `application/port/out`
- `application/service`

Não crie endpoints no contrato sem atualizar o OpenAPI. Não altere o contrato a partir de classes Java sem refletir os schemas, parâmetros e status codes no arquivo YAML.

## Arquitetura obrigatória

1. `adapter/in/web` contém controllers, DTOs, mappers e tratamento HTTP.
2. Controllers dependem de ports de entrada, nunca de repositórios ou entidades JPA.
3. Casos de uso ficam em `application/port/in` e implementações em `application/service`.
4. Persistência é acessada exclusivamente por ports em `application/port/out`.
5. Entidades JPA ficam em `adapter/out/persistence/entity`.
6. O domínio não importa Spring, Jakarta Persistence, HTTP ou infraestrutura.
7. Use uma classe por responsabilidade ou um caso de uso por operação.

## Padrões SOLID

- SRP: separação entre transporte, caso de uso, domínio e persistência.
- OCP: use interfaces e implementações substituíveis para ports e adaptadores.
- LSP: toda implementação de port deve obedecer integralmente seu contrato.
- ISP: ports específicos por caso de uso; evite interfaces de persistência gigantes.
- DIP: controllers e serviços dependem de abstrações, não de implementações concretas.

## DTO e mapeamento

- Crie DTOs de request e response em `adapter/in/web/dto`.
- Não exponha entidades JPA nem records de domínio diretamente no controller.
- Mapeie IDs, datas e enums conforme `openapi.yaml`.
- Aplique validação Bean Validation nos requests.
- Use status `ACTIVE` e `INACTIVE` conforme o contrato existente.
- Preserve `Junior`, `Pleno` e `Sênior` para nível de cargo.
- `createdAt` deve ser `Instant` no domínio e serializado em formato RFC 3339.

## Estrutura dos endpoints

- `GET /employees`: retorna lista de funcionários.
- `POST /employees`: cria funcionário e retorna `201` com `Location` e Employee.
- `DELETE /employees/{id}`: exclui funcionário e retorna `204` ou `404`.
- `GET /employees/search?department=RH`: filtra por departamento.
- `POST /departments`: cria departamento e retorna `201` com `Location`.
- `POST /positions`: cria cargo e retorna `201` com `Location`.

Implemente cada operação como controller HTTP fino. Toda regra de negócio fica no caso de uso ou no domínio.

## Status code

Represente os status definidos no OpenAPI:

- `200`, `201`, `204`
- `400`, `401`, `403`, `404`, `409`, `422`
- `500`, `503`

Use `application/problem+json` e o `ProblemDetails` compartilhado para erros. Validação de Bean Validation deve produzir `400`; violações de regra de negócio devem produzir `422`; conflitos devem produzir `409`; recurso inexistente deve produzir `404`.

Erro interno não deve revelar stack traces, credenciais, SQL ou dados sensíveis.

## Logs estruturados

Adicione um logger SLF4J por classe HTTP ou de aplicação relevante. Não use `System.out`.

Inclua em cada operação logs com contexto estável:

- `operation` ou `operationId`
- `resourceId` ou `employeeId`, quando aplicável
- `department` na busca
- `statusCode`
- `durationMs`
- `traceId` ou identificador de correlação, quando disponível

Use MDC para `traceId` e `correlationId`, evitando dados pessoais desnecessários. Use mensagens com estado do evento, por exemplo: `employee.create.started`, `employee.create.succeeded`, `employee.create.failed`.

Não logue request/response completo, senha, token, e-mail completo ou dados sensíveis por padrão. Para falhas use logger de erro com exceção associada somente em contexto interno seguro.

Exemplo:

```java
log.info("employee.create.succeeded employeeId={} traceId={} durationMs={}",
        employee.id(), MDC.get("traceId"), durationMs);
```

Em produção, configure JSON ou uma plataforma compatível. A configuração padrão pode usar formato legível, mas o skill exige campos estáveis e permite evolução para JSON encoder.

## Spring Boot Actuator

Adicione `spring-boot-starter-actuator` ao Maven.

Exponha endpoints minimamente necessários:

```properties
management.endpoints.web.exposure.include=health,info,metrics,prometheus
management.endpoint.health.probes.enabled=true
management.endpoint.health.show-details=when-authorized
management.info.env.enabled=true
management.metrics.tags.application=${spring.application.name}
```

Não exponha `env`, `configprops`, `heapdump` ou `threaddump` publicamente em ambiente compartilhado.

A aplicação deve ser capaz de expor:

- `/actuator/health`
- `/actuator/health/liveness`
- `/actuator/health/readiness`
- `/actuator/info`
- `/actuator/metrics`
- `/actuator/prometheus`

## Observabilidade por padrão

- Use correlation ID de header ou gere um identificador.
- Propague o identificador em logs e resposta quando suportado.
- Capture duração das operações.
- Use métricas sobre contagem e duração sem adicionar dados sensíveis como tags.
- Evite tags com e-mail, nome, ID de colaborador ou parâmetro de busca livre.

## Testes obrigatórios

Crie testes unitários para casos de uso e mappers, e testes de integração para os controllers.

Cubra:

- respostas `200`, `201`, `204` e `404`
- erros `400`, `409`, `422` e `500`
- validação de request
- ausência e não existência de recurso
- compatibilidade dos campos com `openapi.yaml`
- exposição básica do Actuator

Execute `mvn test` e valide o contrato OpenAPI após as alterações.

## Critérios de aceite

- Todos os endpoints do OpenAPI estão implementados.
- Controllers são finos e dependem de ports de entrada.
- Serviços aplicam SOLID e não dependem de Spring/JPA internamente.
- DTOs não vazam entidades JPA.
- Erros seguem RFC 7807 e status padronizados.
- Cada operação possui logs estruturados sem dados sensíveis.
- Actuator está configurado com endpoints seguros e health probes.
- `mvn test` passa e o OpenAPI continua coerente.
