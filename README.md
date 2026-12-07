# Employee Management

API em Java 17 e Spring Boot 3.4 para gerenciamento de funcionários, departamentos e cargos. O projeto usa Spring Data JPA, Liquibase, Kafka, Micrometer/Prometheus e OpenTelemetry.

## Arquitetura

O projeto segue Arquitetura Hexagonal (Ports and Adapters):

- `domain/model`: entidades e regras do domínio, sem dependência de Spring, JPA ou Kafka.
- `application/port/in`: contratos dos casos de uso expostos pela aplicação.
- `application/port/out`: contratos de persistência e integração.
- `application/service`: implementação dos casos de uso.
- `adapter/in/web`: controllers REST, DTOs e validação HTTP.
- `adapter/in/messaging`: consumidores Kafka.
- `adapter/out/persistence`: entidades JPA, repositórios Spring Data e adaptadores de persistência.
- `adapter/out/messaging`: publicador do outbox e integração com Kafka.

O contrato HTTP é versionado em `openapi.yaml`. Registros de empregados, departamentos e cargos são persistidos pela camada JPA.

## Banco de dados padrão

**Por padrão, o projeto usa H2 em memória.**

Configuração padrão:

- JDBC URL: `jdbc:h2:mem:employee_management;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
- usuário: `sa`
- senha: vazia
- console H2: <http://localhost:8080/h2-console>

As migrações são aplicadas pelo Liquibase. O H2 não persiste dados após a reinicialização da aplicação.

PostgreSQL não é configurado como padrão. Trocas de banco exigem configuração explícita de datasource, driver, dialeto e validação de migrações.

## Requisitos

- JDK 17+
- Maven 3.9+
- Docker Desktop ou Docker Engine, somente para execução em containers
- Kafka local ou acessível, somente para testar eventos assíncronos

Não há Maven Wrapper neste repositório. Use um Maven instalado ou execute os objetivos Maven pelo Maven disponibilizado pela IDE.

## Build e testes

```bash
mvn clean test
mvn clean verify
```

O `verify` gera o relatório JaCoCo em `target/site/jacoco/index.html` e aplica a cobertura configurada no Maven.

CI:

```bash
mvn --batch-mode --no-transfer-progress clean verify
```

## Executar localmente

```bash
mvn spring-boot:run
```

A API inicia em `http://localhost:8080`.

Variáveis úteis:

```text
DB_DDL_MODE=validate
DB_SHOW_SQL=false
H2_CONSOLE_ENABLED=true
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_CONSUMER_GROUP=employee-management
TRACING_SAMPLING_PROBABILITY=0.1
OTEL_EXPORTER_OTLP_TRACES_ENDPOINT=http://localhost:4318/v1/traces
```

No PowerShell, por exemplo:

```powershell
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:9092"
mvn spring-boot:run
```

## Swagger e OpenAPI

O contrato completo está em [`openapi.yaml`](./openapi.yaml).

O projeto não possui uma dependência SpringDoc configurada e, portanto, não expõe uma página Swagger por padrão neste estado. Depois de adicionar SpringDoc/OpenAPI, o endereço típico será:

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- especificação OpenAPI: <http://localhost:8080/v3/api-docs>

Até essa integração ser implementada, use `openapi.yaml` como fonte e o Swagger Editor ou uma ferramenta compatível para visualizar o contrato.

## Docker

Neste estado, o repositório não possui `Dockerfile` nem `docker-compose.yml`. Os comandos abaixo documentam a forma esperada depois que esses artefatos forem adicionados.

Quando houver um `Dockerfile`, construir e executar a aplicação será:

```bash
docker build -t employee-management:local .
docker run --rm -p 8080:8080 employee-management:local
```

Para apontar a aplicação para outra dependência:

```bash
docker run --rm -p 8080:8080 \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
  employee-management:local
```

Não coloque credenciais reais no `Dockerfile`, Compose ou README. Use variáveis de ambiente ou secrets da plataforma.

## Docker Compose

Após adicionar um `docker-compose.yml`, o fluxo esperado será:

```bash
docker compose up --build
docker compose ps
docker compose logs -f employee-management
docker compose down
```

Um compose mínimo deve definir a aplicação, o Kafka e, quando necessário, o banco. Não se deve declarar essa execução como disponível enquanto os arquivos não existirem no repositório.

## Exemplos de chamadas da API no Postman

Use `http://localhost:8080` como base URL. Crie cada requisição no Postman, selecione o método indicado e configure **Body → raw → JSON** quando houver corpo. Os exemplos usam dados fictícios.

### Criar departamento

- **Method:** `POST`
- **URL:** `http://localhost:8080/departments`
- **Headers:** `Content-Type: application/json`
- **Body → raw → JSON:**

```json
{
  "name": "RH",
  "costCenterCode": "CC-RH-001"
}
```

### Criar cargo

- **Method:** `POST`
- **URL:** `http://localhost:8080/positions`
- **Headers:** `Content-Type: application/json`
- **Body → raw → JSON:**

```json
{
  "title": "Desenvolvedor",
  "level": "Pleno"
}
```

### Criar funcionário

- **Method:** `POST`
- **URL:** `http://localhost:8080/employees`
- **Headers:**
  - `Content-Type: application/json`
  - `X-Correlation-ID: exemplo-criacao-001` (opcional)
- **Body → raw → JSON:**

```json
{
  "name": "Ada Lovelace",
  "email": "ada@example.test",
  "departmentId": 1,
  "positionId": 1,
  "status": "ACTIVE"
}
```

Os IDs de departamento e cargo devem corresponder a registros existentes.

### Listar funcionários

- **Method:** `GET`
- **URL:** `http://localhost:8080/employees`
- **Body:** nenhum

### Buscar funcionários por departamento

- **Method:** `GET`
- **URL:** `http://localhost:8080/employees/search?department=RH`
- **Body:** nenhum

### Desativar funcionário

A operação atual não exclui fisicamente o registro. Ela realiza uma transição `ACTIVE -> INACTIVE`.

- **Method:** `DELETE`
- **URL:** `http://localhost:8080/employees/1`
- **Body:** nenhum

Uma repetição para um funcionário já inativo não gera outro evento.

## Eventos assíncronos

A comunicação de lifecycle utiliza Apache Kafka e Transactional Outbox:

1. A alteração do funcionário e o evento pendente são persistidos na mesma transação local.
2. Um publicador agendado consulta os eventos pendentes.
3. O publicador envia a mensagem para o tópico correspondente e aguarda uma confirmação do broker antes de marcar o outbox como publicado.
4. O listener Kafka processa a mensagem e persiste o histórico em `employee_events` antes da confirmação do offset.
5. Reentregas são idempotentes pelo `eventId`.

Tópicos padrão:

- `employee.created.v1`
- `employee.status-changed.v1`

Os tópicos podem ser sobrescritos por `KAFKA_EMPLOYEE_CREATED_TOPIC` e `KAFKA_EMPLOYEE_STATUS_CHANGED_TOPIC`; o broker usa `KAFKA_BOOTSTRAP_SERVERS` (padrão `localhost:9092`).

Falhas de consumo recebem até três tentativas com backoff de um segundo e, depois, são encaminhadas para `<topic>.DLT`. O envio HTTP não aguarda o consumidor processar o evento. O publisher roda em tarefa agendada; embora `KafkaTemplate.send` seja assíncrono, o publisher espera até dez segundos pela confirmação antes de marcar o evento como publicado.

Veja também [KAFKA_EVENTS.md](./KAFKA_EVENTS.md).

## Observabilidade e Actuator

Endpoints habilitados:

- `GET /actuator/health`
- `GET /actuator/health/liveness`
- `GET /actuator/health/readiness`
- `GET /actuator/info`
- `GET /actuator/metrics`
- `GET /actuator/prometheus`

Não exponha `env`, `configprops`, `heapdump` ou `threaddump` em ambiente compartilhado.

Métricas são exportadas por Prometheus. Tracing é preparado para Micrometer/OpenTelemetry com exportação OTLP, mas um collector externo precisa estar instalado e configurado. Mais detalhes em [OBSERVABILITY.md](./OBSERVABILITY.md).

## Kit de skills

As skills operacionais ficam em [`.github/skills`](./.github/skills). A documentação de governança, PRD, SPEC e ADRs está na branch [`feature/skills-governance-kit`](https://github.com/dioneitrindade/employee-management/tree/feature/skills-governance-kit):

- [PRD](https://github.com/dioneitrindade/employee-management/blob/feature/skills-governance-kit/docs/prd.md)
- [SPEC](https://github.com/dioneitrindade/employee-management/blob/feature/skills-governance-kit/docs/spec.md)
- [ADRs](https://github.com/dioneitrindade/employee-management/tree/feature/skills-governance-kit/docs/adr)
- [Diário de uso da IA](https://github.com/dioneitrindade/employee-management/blob/feature/skills-governance-kit/docs/AI_USAGE.md)

## Documentação do projeto

- `openapi.yaml`: contrato REST;
- `KAFKA_EVENTS.md`: eventos e consistência assíncrona;
- `OBSERVABILITY.md`: logs, métricas e tracing;
- `docs/architecture`: diagramas da arquitetura;
- `.github/skills`: instruções operacionais para agentes;
- [`docs/AI_USAGE.md`](https://github.com/dioneitrindade/employee-management/blob/feature/skills-governance-kit/docs/AI_USAGE.md): diário de uso de agentes.
