---
name: create-entities
description: Cria ou altera entidades do domínio e seus mapeamentos de persistência no projeto Employee Management, preservando a arquitetura hexagonal.
---

# Skill: criação de entidades

Use esta skill sempre que uma tarefa pedir para criar, alterar ou revisar uma entidade de domínio neste repositório.

## Regras obrigatórias

1. Mantenha os modelos de domínio em `src/main/java/com/dioneitrindade/employeemanagement/domain/model` e não os anote com Spring ou Jakarta Persistence.
2. Para cada entidade nova, crie um modelo de domínio (preferencialmente `record` imutável) e uma entidade JPA separada em `adapter/out/persistence/entity`.
3. Crie ou atualize o repositório Spring Data em `adapter/out/persistence/repository`, o port de saída em `application/port/out` e o adaptador em `adapter/out/persistence`. O adaptador é responsável pelo mapeamento entre domínio e JPA.
4. Use `Long` como identificador, `@GeneratedValue(strategy = GenerationType.IDENTITY)` na entidade JPA e construtor sem argumentos `protected` para JPA.
5. Persista enums com `@Enumerated(EnumType.STRING)`. Não use ordinal para evitar que mudanças na ordem alterem os dados gravados.
6. Prefira `Instant` para datas e horários. Nomeie colunas em `snake_case` quando diferirem do atributo Java.
7. O domínio não deve depender de JPA, Spring, banco de dados ou detalhes HTTP. Não coloque entidades JPA nos ports nem exponha entidades JPA na API.
8. Atualize testes e documentação pertinentes. Preserve os campos e regras fornecidos pelo solicitante; não invente relações JPA para substituir identificadores de domínio sem requisito explícito.
9. Garanta que nomes de tabela/coluna sejam explícitos quando necessários, e aplique restrições de nulidade/unicidade somente quando exigidas pelas regras do domínio.
10. Execute `mvn test` após as alterações, se o ambiente permitir, e informe qualquer limitação.

## Estrutura de referência

- Domínio: `domain/model/<Nome>.java`
- Port de persistência: `application/port/out/<Nome>PersistencePort.java`
- Entidade JPA: `adapter/out/persistence/entity/<Nome>JpaEntity.java`
- Repositório: `adapter/out/persistence/repository/<Nome>JpaRepository.java`
- Adaptador: `adapter/out/persistence/<Nome>PersistenceAdapter.java`
