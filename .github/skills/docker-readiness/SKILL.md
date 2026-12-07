---
name: docker-readiness
description: Executa a preparação completa do Employee Management para Docker, criando Dockerfile, Compose, configuração externa, PostgreSQL, Kafka e documentação para executar toda a aplicação em containers ou localmente.
---

# Skill: prontidão Docker completa

Use esta skill para preparar ou revisar o Employee Management para execução completa via Docker Compose e também para execução local opcional.

## Escopo de execução

Ao ser invocada, esta skill deve **criar ou atualizar os artefatos de execução**, não apenas explicar a configuração.

Gere e valide:

- `Dockerfile` funcional;
- `docker-compose.yml` completo;
- `.dockerignore`;
- `.env.example` sem secrets reais;
- configuração Spring externa via variáveis;
- integração com PostgreSQL;
- integração com Kafka e Zookeeper ou KRaft, quando o projeto exigir;
- configuração Liquibase para inicialização do banco;
- instruções no `README.md`;
- arquivos de healthcheck ou scripts auxiliares apenas quando necessários.

Não implemente a aplicação em si nem altere código Java além do necessário para suporte Docker/configuração. Não exija Docker para executar o projeto localmente.

## Arquitetura Docker obrigatória

A stack completa deve permitir executar em containers:

```text
application -> PostgreSQL
application -> Kafka
Kafka        -> Zookeeper ou KRaft
```

Para o cenário completo, o Compose deve subir:

1. PostgreSQL;
2. Kafka;
3. Employee Management;
4. opcionalmente Zookeeper caso a configuração Kafka escolhida dependa dele.

O broker pode ser único para desenvolvimento; o tópico ainda deve ser criado pelo Spring ou por configuração explícita.

## Dockerfile

Crie Dockerfile multi-stage para Java 17:

- estágio `build`: Maven/JDK;
- estágio `runtime`: JRE mínimo;
- usuário não-root;
- executável JAR único em `/app/app.jar`;
- porta `8080` configurável por `SERVER_PORT`;
- entrypoint `java -jar /app/app.jar`;
- build não deve exigir PostgreSQL ou Kafka;
- build não deve depender de arquivos locais fora do contexto;
- use Maven Wrapper quando disponível.

Configuração mínima:

```dockerfile
FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
COPY src ./src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN addgroup --system spring && adduser --system --ingroup spring spring
COPY --from=build /workspace/target/*.jar app.jar
USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

Adapte o Dockerfile ao Maven Wrapper real do projeto. Se testes forem necessários no build, use `mvn verify`, mas não bloqueie a imagem por Docker/Kafka indisponíveis durante testes unitários.

## docker-compose.yml

Crie uma stack com nomes estáveis e variáveis externas.

Exemplo de composição funcional:

```yaml
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: ${POSTGRES_DB:-employee_management}
      POSTGRES_USER: ${POSTGRES_USER:-employee}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD:-employee}
    ports:
      - "${POSTGRES_PORT:-5432}:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER:-employee} -d ${POSTGRES_DB:-employee_management}"]
      interval: 5s
      timeout: 5s
      retries: 10

  kafka:
    image: apache/kafka:3.8.1
    environment:
      KAFKA_NODE_ID: 1
      KAFKA_PROCESS_ROLES: broker,controller
      KAFKA_CONTROLLER_LISTENER_NAMES: CONTROLLER
      KAFKA_LISTENERS: PLAINTEXT://0.0.0.0:9092,CONTROLLER://0.0.0.0:9093
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT
      KAFKA_CONTROLLER_QUORUM_VOTERS: 1@kafka:9093
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR: 1
      KAFKA_TRANSACTION_STATE_LOG_MIN_ISR: 1
    ports:
      - "${KAFKA_EXTERNAL_PORT:-9094}:9092"

  app:
    build:
      context: .
    depends_on:
      postgres:
        condition: service_healthy
      kafka:
        condition: service_started
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/${POSTGRES_DB:-employee_management}
      SPRING_DATASOURCE_USERNAME: ${POSTGRES_USER:-employee}
      SPRING_DATASOURCE_PASSWORD: ${POSTGRES_PASSWORD:-employee}
      SPRING_JPA_DATABASE_PLATFORM: org.hibernate.dialect.PostgreSQLDialect
      SPRING_JPA_HIBERNATE_DDL_AUTO: validate
      SPRING_LIQUIBASE_ENABLED: "true"
      SPRING_LIQUIBASE_CHANGE_LOG: classpath:db/migration/db.changelog-master.yaml
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:9092
      SERVER_PORT: 8080
    ports:
      - "${APP_PORT:-8080}:8080"

volumes:
  postgres_data:
```

A imagem Kafka deve ser adaptada ao repositório e à versão efetivamente disponível. Se o projeto usar Zookeeper, substitua a configuração por uma stack KRaft/Zookeeper válida e documentada.

## Dependências de aplicação

Adicione ao projeto, quando ausentes:

- `liquibase-core`;
- driver PostgreSQL `org.postgresql:postgresql`;
- Spring Kafka já necessário pela aplicação;
- Actuator se healthcheck HTTP for usado.

Não remova H2, pois a execução local sem Docker pode continuar usando H2.

## Configuração da aplicação

Atualize `application.properties` ou crie profiles sem eliminar o modo local.

Modo padrão/H2:

```properties
spring.datasource.url=${DB_URL:jdbc:h2:mem:employee_management;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE}
spring.datasource.driver-class-name=${DB_DRIVER:org.h2.Driver}
spring.datasource.username=${DB_USERNAME:sa}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=${DB_DDL_MODE:create-drop}
spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
```

Modo Docker/PostgreSQL via Compose:

- use `SPRING_DATASOURCE_URL`;
- use `SPRING_DATASOURCE_USERNAME`;
- use `SPRING_DATASOURCE_PASSWORD`;
- use `SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.PostgreSQLDialect`;
- use `SPRING_JPA_HIBERNATE_DDL_AUTO=validate`;
- use `SPRING_LIQUIBASE_ENABLED=true`;
- use `SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092`.

Se Liquibase estiver ativo, não deixe `create-drop` em Docker. PostgreSQL deve usar Liquibase como fonte do schema.

## `.env.example`

Inclua valores não secretos para desenvolvimento:

```dotenv
POSTGRES_DB=employee_management
POSTGRES_USER=employee
POSTGRES_PASSWORD=employee
POSTGRES_PORT=5432
KAFKA_EXTERNAL_PORT=9094
APP_PORT=8080
```

Não coloque senhas reais no repositório. Documente que o Compose deve ser iniciado a partir da cópia `.env.example` para `.env` apenas em ambiente local.

## `.dockerignore`

Exclua:

- `.git/`;
- `.idea/`, `.vscode/`;
- `target/`;
- `*.log`;
- dados locais H2;
- `.env` real;
- credenciais e arquivos temporários.

## Liquibase

Confirme que o changelog master existe em:

```text
src/main/resources/db/migration/db.changelog-master.yaml
```

Os scripts SQL/YAML devem ser compatíveis com PostgreSQL e H2. Evite sintaxe exclusiva sem justificativa. Valide:

- dependências de tabelas antes de `employees`;
- tipos de identidade em PostgreSQL;
- `TIMESTAMP WITH TIME ZONE`;
- CLOB/text em PostgreSQL;
- dados fictícios somente em mudança aprovada para ambiente;
- rollback explícito em todos os changesets.

## Kafka

Garanta que toda a integração de eventos funcione na stack:

- container Kafka acessível pela aplicação em `kafka:9092`;
- porta externa opcional em `localhost:9094`;
- tópicos configurados pelo Spring ou pelo Compose;
- consumidores usam a mesma configuração de bootstrap;
- retries e DLT apontam para nomes válidos;
- o app aguarda o Kafka ou trata indisponibilidade sem quebrar o startup, conforme política adotada.

Não torne o Kafka obrigatório em `mvn test`; mocks unitários devem permanecer independentes do broker real.

## Healthchecks

Configure PostgreSQL com `pg_isready`.

Se o Actuator estiver disponível e estiver presente na imagem, configure healthcheck da aplicação:

```yaml
healthcheck:
  test: ["CMD-SHELL", "wget -qO- http://localhost:8080/actuator/health || exit 1"]
  interval: 10s
  timeout: 5s
  retries: 10
```

Use ferramenta disponível na imagem; não use `wget` ou `curl` sem confirmar que existe.

## Inicialização da stack

Após criar os arquivos, execute as validações possíveis:

```bash
docker compose config
docker compose build app
docker compose up -d postgres kafka
docker compose logs -f postgres kafka
docker compose up -d app
docker compose ps
docker compose logs -f app
```

Quando o Docker estiver disponível, confirme:

- aplicação inicia;
- Liquibase aplica as migrations;
- PostgreSQL responde;
- Kafka responde;
- endpoint da aplicação responde;
- health checks ficam saudáveis;
- outbox consegue enviar eventos;
- consumer consegue consumi-los;
- dados sobrevivem ao reiniciar o Compose sem `-v`;
- volume pode ser apagado conscientemente com `docker compose down -v`.

## Execução local opcional

Preserve os comandos:

```bash
mvn clean spring-boot:run
mvn clean package
java -jar target/employee-management-0.0.1-SNAPSHOT.jar
```

Localmente a aplicação pode usar H2 por padrão e Kafka de localhost se configurado.

## Documentação do README

Documente:

- pré-requisitos Docker, Docker Compose e Java;
- execução rápida completa;
- execução local sem Docker;
- execução local com PostgreSQL via Compose;
- variáveis necessárias;
- comandos de build e logs;
- encerramento da stack;
- exclusão do volume;
- troubleshooting de porta, banco e Kafka;
- confirmação de health endpoints.

## Comandos de entrega

Fluxo recomendado após a implementação:

```bash
docker compose config
mvn clean test
docker compose build
docker compose up -d
docker compose ps
docker compose logs --tail=100 app
```

## Critérios de aceite

- `docker compose config` aceita os arquivos;
- `docker compose build` gera a imagem da aplicação;
- `docker compose up` inicia PostgreSQL, Kafka e aplicação;
- PostgreSQL persiste dados no volume;
- Liquibase cria o schema no PostgreSQL;
- aplicação inicia com `SPRING_DATASOURCE_*` e `SPRING_KAFKA_BOOTSTRAP_SERVERS`;
- DDL automático não substitui migrations;
- H2 continua disponível localmente;
- Kafka está acessível entre containers e externo em localhost quando configurado;
- endpoints iniciam e respondem;
- logs não contêm secrets;
- README explica Docker e execução local;
- nenhuma credencial real é versionada.

## Limite da skill

Esta skill é executável e deve produzir os artefatos Docker. Se ferramentas Docker não estiverem disponíveis, não alegue sucesso da execução: documente a impossibilidade e execute validações estáticas disponíveis como `docker compose config` e build Maven.
