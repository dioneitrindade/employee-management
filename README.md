# Employee Management

Aplicação de gestão de funcionários em Java 17, Spring Boot, Maven, Spring Data JPA e H2, organizada segundo arquitetura hexagonal (Ports and Adapters).

## Requisitos

- JDK 17+
- Maven 3.9+ (ou use o Maven Wrapper, se adicionado)

## Executar

```bash
mvn spring-boot:run
```

A aplicação usa um banco H2 em memória. Console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:employee_management`, usuário `sa`, senha vazia).

## Organização

- `domain/model`: modelos e regras do domínio, sem dependência de Spring/JPA.
- `application/port/in`: portas de entrada (casos de uso).
- `application/port/out`: portas de saída para persistência e integrações.
- `application/service`: orquestração dos casos de uso.
- `adapter/in/web`: adaptadores de entrada HTTP.
- `adapter/out/persistence`: adaptadores de saída JPA, entidades de persistência e repositórios Spring Data.

Os modelos de domínio são `Employee`, `Department` e `Position`. O funcionário mantém `departmentId` e `positionId` como identificadores, evitando acoplar o domínio a associações JPA.

## Skills

A skill do repositório para orientar a criação de novas entidades está em `.github/skills/create-entities/SKILL.md`.
