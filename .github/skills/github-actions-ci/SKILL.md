---
name: github-actions-ci
 description: Define a criação de uma pipeline completa de Integração Contínua com GitHub Actions para o Employee Management, sem executar a aplicação nem gerar workflows até que a skill seja explicitamente executada.
---

# Skill: integração contínua com GitHub Actions

Use esta skill quando solicitar a criação ou revisão da pipeline de Integração Contínua do Employee Management com GitHub Actions.

## Escopo

- Esta skill contém instruções exclusivas para CI/CD com GitHub Actions.
- Criar ou consultar esta skill não cria workflows, modifica ambientes, secretos ou configurações do repositório.
- A execução da implementação deve ocorrer somente com solicitação explícita posterior.
- A pipeline deve cobrir todos os ambientes relevantes do projeto, sem misturar credenciais ou secrets entre eles.

## Ambientes obrigatórios

Configure os ambientes separados do GitHub Actions:

1. `development`;
2. `test`;
3. `staging`;
4. `production`.

Caso o projeto já possua nomes diferentes, mantenha compatibilidade por mapeamento explícito e documentado. Não altere código de produção sem necessidade para configurar CI.

### Development

- build e testes rápidos;
- H2 permitido;
- Liquibase pode ser aplicado em banco temporário;
- Docker Compose pode ser usado para validação adicional;
- deployments não são obrigatórios;
- falhas bloqueiam pull requests.

### Test

- ambiente principal das validações automatizadas;
- Maven, JUnit, JaCoCo e testes de integração;
- PostgreSQL e Kafka preferencialmente via services ou Testcontainers;
- Liquibase aplicado antes dos testes;
- artefatos de teste e cobertura publicados;
- ambiente usado por pull requests e pushes em `feature/*`.

### Staging

- build de produção;
- validação Docker;
- execução da imagem em container;
- smoke tests;
- migrations Liquibase validadas;
- PostgreSQL isolado;
- Kafka isolado;
- execução somente após aprovação ou promotor definido.

### Production

- deploy protegido por environment protection rules;
- revisão humana obrigatória quando disponível;
- branch protegida;
- migrations auditáveis;
- rollback documentado;
- estratégia de release controlada;
- secrets não armazenados no workflow.

## Estrutura esperada

```text
.github/
├── workflows/
│   ├── ci.yml
│   ├── docker.yml
│   └── cd.yml
└── environments/
    └── README.md
```

Os nomes podem variar, mas devem ser consistentes e documentados. Não gere workflows duplicados sem justificativa.

## Pipeline CI mínima

Quando executada, a implementação deve incluir pelo menos:

- disparo em `pull_request` para branches protegidas;
- disparo em `push` para `main`, `develop` e branches `feature/*` relevantes;
- checkout com histórico suficiente;
- setup de Java 17;
- cache do Maven;
- execução dos testes;
- geração de cobertura JaCoCo;
- validação Maven;
- scan da imagem Docker;
- validação do Docker Compose;
- upload de artefatos em caso de falha;
- cancelamento de execuções obsoletas.

Exemplo de gatilhos:

```yaml
on:
  pull_request:
  push:
    branches:
      - main
      - develop
      - "feature/**"

concurrency:
  group: ci-${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true
```

## Build Java

Configuração esperada:

- Java 17;
- Maven Wrapper preferencial;
- cache baseado no `pom.xml`;
- comando principal:

```bash
./mvnw clean verify
```

ou, caso não exista wrapper:

```bash
mvn clean verify
```

Regras:

- não execute Docker/Kafka real em testes unitários;
- use PostgreSQL real para integração quando necessário;
- use H2 apenas em testes locais rápidos;
- não declare Testcontainers sem Docker disponível;
- valide Liquibase em ambiente temporário;
- aceite cobertura informada pelo projeto sem reduzir artificialmente thresholds;
- publique relatórios JaCoCo como artefato;
- publique logs e relatórios de testes em caso de falha.

## PostgreSQL no CI

Defina PostgreSQL como `service` ou via Testcontainers no job apropriado.

Exemplo de service:

```yaml
services:
  postgres:
    image: postgres:16-alpine
    env:
      POSTGRES_DB: employee_management_test
      POSTGRES_USER: employee
      POSTGRES_PASSWORD: employee
    ports:
      - 5432:5432
    options: >-
      --health-cmd "pg_isready -U employee -d employee_management_test"
      --health-interval 10s
      --health-timeout 5s
      --health-retries 10
```

Variáveis comuns:

- `DB_URL`;
- `DB_USERNAME`;
- `DB_PASSWORD`;
- `DB_DDL_MODE=validate`;
- `SPRING_LIQUIBASE_ENABLED=true`.

Não use o banco de PostgreSQL da produção em pipelines de CI.

## Kafka no CI

Use Kafka apenas nos jobs que validam publicação/consumo real.

Opções:

- serviço Docker Compose;
- Testcontainers;
- Redpanda compatível com Kafka;
- serviço oficial de Kafka configurado para KRaft ou Zookeeper.

O CI deve testar:

- inicialização do broker;
- conexão da aplicação;
- publicação do outbox;
- consumo de eventos;
- idempotência por `eventId`;
- persistência antes do ack;
- retry/DLT, quando implementados;
- ausência de eventos em falhas.

Não confunda broker em memória ou mocks com integração real.

## Docker no CI

A pipeline Docker deve:

- usar BuildKit;
- criar imagem da aplicação;
- executar `docker compose config`;
- testar build da imagem;
- subir PostgreSQL e Kafka;
- iniciar a aplicação;
- aguardar migrations;
- executar smoke test HTTP;
- remover containers e volumes;
- fazer logout do registry ao finalizar.

Exemplo:

```bash
docker compose config
docker compose build app
docker compose up -d postgres kafka
docker compose up -d app
docker compose ps
docker compose logs app
```

Não publique imagens em tags reais sem autorização ou sem secrets configurados.

## Secrets e variáveis

Separe por tipo:

- `secrets`: credenciais, passwords, tokens e chaves;
- `vars`: portas, hosts não secretos e nomes de tópicos;
- `environment`: settings específicos por ambiente.

Não exponha secrets em logs. Não use `echo` em valores sensíveis. Use `pull_request` com cuidado em repositórios forks: secrets não estão disponíveis.

Nomes sugeridos:

- `SPRING_DATASOURCE_URL`;
- `SPRING_DATASOURCE_USERNAME`;
- `SPRING_DATASOURCE_PASSWORD`;
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`;
- `POSTGRES_DB`;
- `POSTGRES_USER`;
- `POSTGRES_PASSWORD`;
- `REGISTRY_USERNAME`;
- `REGISTRY_PASSWORD`;
- `DEPLOY_URL`;
- `DEPLOY_TOKEN`.

O projeto deve conter `.env.example`, mas nunca credenciais reais.

## Segurança da pipeline

Inclua:

- permissions mínimas;
- branches protegidas;
- pinning de actions por tag ou SHA;
- dependabot para actions e Maven, quando aplicável;
- scan de dependências;
- scan de vulnerabilidades da imagem;
- verificação de licenças somente se exigida;
- validação de Docker Compose;
- validação de manifestos;
- timeout em jobs;
- concurrency por branch;
- artifacts com retenção limitada;
- não usar `pull_request_target` sem necessidade.

Exemplo:

```yaml
permissions:
  contents: read

concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true

timeout-minutes: 30
```

## Artefatos

Publique:

- relatórios JaCoCo;
- relatórios JUnit/Surefire;
- logs de integração;
- imagem ou digest, somente em release quando autorizado;
- logs Liquibase;
- relatório Docker Compose;
- resultados de smoke test.

Configuração típica:

```yaml
- uses: actions/upload-artifact@v4
  with:
    name: test-results
    path: |
      target/surefire-reports/
      target/site/jacoco/
    if-no-files-found: warn
    retention-days: 7
```

## Deploy por ambiente

### Development

- build;
- test;
- sem deploy obrigatório;
- validação Docker opcional.

### Test

- build completo;
- integração PostgreSQL/Kafka;
- migrations;
- cobertura;
- execução da stack.

### Staging

- build da imagem;
- push para registry staging;
- deploy no ambiente configurado;
- smoke tests;
- rollback disponível.

### Production

- requer aprovação;
- usa artefato já validado;
- não reconstrói a aplicação inesperadamente;
- registra release/tag/digest;
- aplica migrations controladas;
- executa health checks;
- rollback ou rollback plan documentado.

## Deploy containerizado

Se o deploy usar Docker Compose ou registry:

- use digest da imagem em vez de `latest`;
- reutilize o mesmo artefato testado;
- configure secrets no environment;
- faça healthcheck antes de considerar sucesso;
- grave release ID e commit SHA;
- pare ou substitua containers somente conforme estratégia segura;
- não apague volumes PostgreSQL no deploy.

## Rollback

Para cada deploy:

- manter imagem anterior disponível;
- manter digest anterior registrado;
- Liquibase rollback não deve ser automático sem validação;
- staging deve testar reversão de migrations;
- production deve ter runbook;
- rollback de aplicação não substitui rollback de schema incompatível;
- migrações destrutivas exigem aprovação.

## Workflows sugeridos

### CI

```yaml
name: CI

on:
  pull_request:
  push:
    branches: [main, develop, "feature/**"]

permissions:
  contents: read

jobs:
  tests:
    runs-on: ubuntu-latest
    timeout-minutes: 30
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "17"
          cache: maven
      - run: ./mvnw clean verify
```

O workflow real deve adicionar jobs separados para unitários, integrações, Docker e segurança.

### CD

CD deve estar em workflow separado e somente disparado após sucesso do CI ou por tag/aprovação.

## Validação da skill

Quando solicitada a implementação desta skill:

1. liste os workflows existentes antes de adicionar novos;
2. confirme Java 17 e Maven Wrapper;
3. confirme a existência dos Dockerfiles e Compose;
4. configure jobs para todos os ambientes pertinentes;
5. execute `docker compose config` no runner;
6. execute testes Maven;
7. valide migrations em PostgreSQL;
8. valide stack Docker em staging de CI;
9. publique resultados e artefatos;
10. não execute deploy real sem environment e credenciais;
11. informe limites de secrets e infraestrutura;
12. não alegue que deploy ou integração real ocorreu sem evidência do runner.

## Limites

Criar esta skill não cria workflows, environments, secrets, registries ou jobs. Ela também não implementa deploy nem executa a pipeline. Implementação e alteração dos arquivos GitHub Actions exige solicitação explícita posterior.
