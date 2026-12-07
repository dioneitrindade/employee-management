---
name: liquibase-migration
description: Orienta a criação de migrações Liquibase completas para o Employee Management, incluindo schema das entidades JPA, relacionamentos, employee_events, dados fictícios e rollback explícito.
---

# Skill: geração de migrações Liquibase

Use esta skill ao criar, revisar ou ampliar migrações Liquibase para o Employee Management.

## Escopo

- Esta skill orienta migrações; criá-la ou consultá-la não implementa Liquibase, dependências, configurações ou changelogs por si só.
- Preserve o comportamento das entidades JPA e a compatibilidade entre os bancos suportados.
- Não use `ddl-auto=create`, `create-drop` ou geração automática como substituto das migrações em ambientes controlados.
- Todo changeset, inclusive o de dados fictícios, **deve ter rollback explícito**.
- Dados adicionados por uma migração devem ser claramente fictícios, determinísticos e sem dados pessoais reais.

## Estrutura padrão

```text
src/main/resources/
└── db/
    └── changelog/
        ├── db.changelog-master.yaml
        └── changes/
            ├── 001-create-departments.yaml
            ├── 002-create-positions.yaml
            ├── 003-create-employees.yaml
            ├── 004-create-employee-event-outbox.yaml
            ├── 005-create-employee-events.yaml
            └── 006-insert-fictitious-data.yaml
```

O changelog mestre deve incluir os arquivos nesta ordem:

1. `departments`;
2. `positions`;
3. `employees`;
4. `employee_event_outbox`;
5. `employee_events`;
6. `fictitious-data`.

Use `databaseChangeLog`, `include` e `relativeToChangelogFile: true`.

## Convenções

- Tabelas e colunas em snake_case.
- IDs e foreign keys como `BIGINT`.
- IDs gerados por identidade em `departments`, `positions`, `employees` e `employee_events`.
- `TIMESTAMP WITH TIME ZONE` para campos `Instant`, compatibilizando com H2 e o banco alvo.
- Enums persistidos como texto (`VARCHAR(20)`).
- Payload de eventos como `TEXT` ou `CLOB`, conforme suporte do banco.
- Constraints únicas explícitas:
  - `departments.cost_center_code`;
  - `employees.email`;
  - `employee_events.event_id`;
  - `employee_event_outbox.event_id` como chave primária.

## Mapeamento completo das entidades

### departments — `DepartmentJpaEntity`

- `id`: BIGINT, primary key, identidade.
- `name`: VARCHAR(255), NOT NULL.
- `cost_center_code`: VARCHAR(255), NOT NULL, UNIQUE.

### positions — `PositionJpaEntity`

- `id`: BIGINT, primary key, identidade.
- `title`: VARCHAR(255), NOT NULL.
- `level`: VARCHAR(20), NOT NULL.
- Valores válidos: `JUNIOR`, `PLENO`, `SENIOR`.

### employees — `EmployeeJpaEntity`

- `id`: BIGINT, primary key, identidade.
- `name`: VARCHAR(255), NOT NULL.
- `email`: VARCHAR(255), NOT NULL, UNIQUE.
- `department_id`: BIGINT, nullable, FK para `departments.id`.
- `position_id`: BIGINT, nullable, FK para `positions.id`.
- `created_at`: TIMESTAMP WITH TIME ZONE, NOT NULL.
- `status`: VARCHAR(20), NOT NULL; valores `ACTIVE` e `INACTIVE`.
- Crie índices para `department_id`, `position_id` e `status`. A unique constraint de email já pode fornecer o índice correspondente.
- Use `RESTRICT` ou a política de remoção definida pelo projeto para departamentos/cargos que ainda tenham funcionários.

### employee_event_outbox — `EmployeeEventOutboxJpaEntity`

- `event_id`: VARCHAR(36), primary key.
- `event_type`: VARCHAR(100), NOT NULL.
- `event_version`: INTEGER, NOT NULL.
- `occurred_at`: TIMESTAMP WITH TIME ZONE, NOT NULL.
- `employee_id`: BIGINT, NOT NULL.
- `payload`: TEXT/CLOB, NOT NULL.
- `published_at`: TIMESTAMP WITH TIME ZONE, nullable.
- Não crie FK para `employee_id`: o outbox preserva eventos independentemente do estado posterior do funcionário.
- Crie índice em `(published_at, occurred_at)` para consulta de eventos pendentes.

### employee_events — `EmployeeEventHistoryJpaEntity`

- `id`: BIGINT, primary key, identidade.
- `event_id`: VARCHAR(36), NOT NULL, UNIQUE; chave de idempotência.
- `event_type`: VARCHAR(100), NOT NULL.
- `event_version`: INTEGER, NOT NULL.
- `employee_id`: BIGINT, NOT NULL.
- `previous_status`: VARCHAR(20), nullable.
- `new_status`: VARCHAR(20), nullable.
- `occurred_at`: TIMESTAMP WITH TIME ZONE, NOT NULL.
- `consumed_at`: TIMESTAMP WITH TIME ZONE, NOT NULL.
- Status de transição: `ACTIVE` e `INACTIVE`.
- Não crie FK para `employee_id`, para manter o histórico independente do ciclo de vida do funcionário.
- Crie índice único em `event_id`; avalie índices em `employee_id`, `event_type` e `occurred_at`.

## Relacionamentos e integridade

- Foreign keys:
  - `employees.department_id -> departments.id`;
  - `employees.position_id -> positions.id`.
- Não crie FK em `employee_events.employee_id` ou `employee_event_outbox.employee_id`.
- Use nomes estáveis para primary keys, unique constraints, índices e foreign keys.
- A ordem de criação deve garantir que as tabelas referenciadas existam antes de `employees`.

## Inserção obrigatória de dados fictícios

Inclua changeset próprio para inserir dados fictícios coerentes e úteis à validação do schema. Os inserts devem exercitar entidades, relacionamentos, status e eventos, sem usar nomes, emails ou informações pessoais reais.

Conjunto mínimo sugerido, com valores determinísticos e identificadores únicos:

- departments: um departamento, por exemplo `Engineering`, código `DEPT-TEST-001`;
- positions: ao menos uma posição por nível suportado (`JUNIOR`, `PLENO`, `SENIOR`);
- employees: funcionário(s) com email reservado de exemplo, como `employee.001@example.test`, IDs de departamento/cargo válidos e ambos os status representados;
- employee_event_outbox: evento fictício JSON para funcionário existente, com `event_id`, tipo, versão, instante e `published_at` nulo para representar pendência;
- employee_events: evento fictício consumido, com `event_id` diferente, `event_type`, versão, funcionário, status anterior/novo quando aplicável, `occurred_at` e `consumed_at`.

Regras para os dados:

- Separe inserts de schema em `006-insert-fictitious-data.yaml` para que sejam fáceis de auditar e reverter.
- Respeite as foreign keys: insira departamentos e posições antes de funcionários.
- Para o exemplo inicial, use IDs explícitos e estáveis para relacionar os registros, e confirme que o banco alvo aceita a inserção explícita em colunas identity. Se o banco alvo exigir ajuste de sequence/identity, documente e inclua solução compatível ou adote preconditions/abordagem específica do banco.
- Use datas fixas em UTC para tornar testes reproduzíveis.
- Use payload JSON válido, escapado corretamente em YAML, que corresponda ao contrato de eventos do projeto.
- Não insira dados reais, credenciais, tokens ou PII.
- Não use `loadData` com CSV sem incluir o arquivo de dados, validar encoding e criar rollback das linhas carregadas.
- Os inserts são aplicados uma única vez por Liquibase via registro do changeset; não simule idempotência removendo o controle de execução do Liquibase.

## Rollback obrigatório

Cada changeset deve declarar uma seção `rollback` explícita, inclusive `006-insert-fictitious-data.yaml`.

- Para changesets de tabela, crie rollback com `dropTable`, revertendo dependentes antes das tabelas referenciadas.
- Para índices, constraints ou FKs criados em changeset independente, remova-os explicitamente no rollback.
- Para dados fictícios, use `delete` com chaves naturais/IDs determinísticos e condições específicas, sem apagar registros preexistentes ou genéricos.
- Reverta primeiro os registros que dependem de outros: `employee_events` e outbox, depois employees, positions e departments.
- Não use `deleteAll`, truncates ou limpeza ampla como rollback.
- Teste rollback em banco descartável; nunca execute rollback destrutivo em produção sem plano aprovado.
- Se um changeset não puder ser revertido com segurança, explique a limitação e forneça plano de roll-forward/backup.

Exemplo de insert com rollback direcionado:

```yaml
databaseChangeLog:
  - changeSet:
      id: 006-insert-fictitious-data
      author: dioneitrindade
      changes:
        - insert:
            tableName: departments
            columns:
              - column: { name: id, valueNumeric: 9001 }
              - column: { name: name, value: 'Engineering' }
              - column: { name: cost_center_code, value: 'DEPT-TEST-001' }
      rollback:
        - delete:
            tableName: departments
            where: "id = 9001 AND cost_center_code = 'DEPT-TEST-001'"
```

Este exemplo é ilustrativo; o changeset real deve inserir o conjunto completo na ordem correta e desfazer todos os registros inseridos.

## Autor e rastreabilidade

Todo changeset deve ter `id` único e estável e `author` identificável. Use `context`/labels somente quando houver necessidade real. Não use `runOnChange` sem justificativa. Mudanças destrutivas exigem plano, backup e rollback explícitos.

## Integração Spring e Maven

Somente quando a implementação for autorizada:

- avalie `org.liquibase:liquibase-core` compatível com Spring Boot 3.4.x;
- configure `spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.yaml`;
- use `spring.jpa.hibernate.ddl-auto=validate` quando Liquibase for a fonte de verdade do schema;
- não habilite DDL automático em ambientes controlados.

## Validação antes de concluir

1. Compare todas as tabelas e campos com as entidades JPA.
2. Confira nomes, tipos, nullability, identity, enums, constraints e índices.
3. Valide relacionamentos e ordem de criação.
4. Verifique a unicidade de `employee_events.event_id` e `employees.email`.
5. Confira todos os campos necessários do outbox e do histórico.
6. Execute `mvn liquibase:updateSQL` ou equivalente para o banco configurado.
7. Execute `mvn liquibase:validate`.
8. Aplique os changesets em banco de teste e valide os dados fictícios e as FKs.
9. Execute rollback de cada changeset em banco descartável e confirme que só os registros/tabelas criados são removidos.
10. Execute testes de inicialização e persistência após aplicar as migrações.

## Limite da skill

Criar ou seguir esta skill não implementa Liquibase por conta própria. A implementação real do plugin/dependência, configuração e changelogs requer solicitação explícita. Os dados fictícios e scripts de rollback são requisitos das migrações quando a implementação for autorizada.
