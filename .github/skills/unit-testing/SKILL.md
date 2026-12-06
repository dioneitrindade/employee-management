---
name: unit-testing
description: Orienta a criação e manutenção de testes unitários e de integração no Employee Management, com alta cobertura para domínio e serviços de aplicação, banco real via Testcontainers quando viável e testes de eventos Kafka.
---

# Skill: testes unitários e de integração

Use esta skill quando a tarefa solicitar criar, ampliar, revisar ou executar testes para o Employee Management.

## Escopo

- Esta skill contém instruções para testes. Criar, consultar ou executar a skill, por si só, não altera código de produção, dependências ou configuração.
- Implemente somente os testes solicitados, salvo autorização explícita para alterar código de produção ou build.
- Preserve a arquitetura hexagonal e os princípios SOLID nos testes.
- O projeto usa Java 17, Maven, Spring Boot 3.4.x, JUnit 5 e `spring-boot-starter-test`.

## Testes unitários obrigatórios

- Domínio: cubra invariantes, estados válidos, transições, validações e casos-limite.
- Serviços de aplicação: cubra sucesso, falhas, entidades ausentes, persistência falha e ausência de eventos em operações inválidas.
- Use mocks/fakes dos ports de saída e mantenha os testes independentes de banco, Kafka e Spring.
- Verifique interações relevantes e a ordem entre persistência e publicação, sem testar detalhes internos triviais.

## Testes de integração

- Persistência deve ser validada contra banco real; prefira Testcontainers ao H2 quando houver Docker e o banco alvo exigir compatibilidade específica.
- H2 pode ser usado em testes locais rápidos, mas não substitui a validação de SQL/dialeto diferente do ambiente real.
- Isole dados, use schemas/transações limpas e não declare integração real sem execução efetiva.

## Testes de eventos

- Teste publicação após criação, transição ACTIVE -> INACTIVE, ausência em falhas e repetição.
- Valide contratos: `eventId`, `eventType`, `eventVersion`, `occurredAt`, `employeeId` e status anterior/novo.
- Teste consumidores, idempotência por `eventId`, persistência antes do ack e falhas/retry/DLT.
- Não confunda mocks com broker real.

## Cobertura com JaCoCo

- Meta mínima sugerida: cobertura de linha de 80%.
- Configure JaCoCo no Maven com `prepare-agent`, `report` e `check`.
- O relatório HTML é gerado em `target/site/jacoco/index.html`.
- A regra deve falhar o build no ciclo `verify` quando a cobertura de linhas agregada estiver abaixo de 0.80.
- Não reduza artificialmente o conjunto de classes analisadas nem ignore classes relevantes para atingir a meta.
- Domínio e serviços de aplicação devem ser analisados separadamente além do agregado.

### Configuração Maven aplicada

O plugin JaCoCo 0.8.12 é configurado no `pom.xml` com:

- instrumentação antes dos testes;
- relatório no ciclo `verify`;
- regra `LINE/COVEREDRATIO/minimum=0.80` no bundle.

### Como executar e medir

```bash
mvn clean test
mvn clean test jacoco:report
mvn clean verify
```

- `mvn clean test`: executa os testes unitários.
- `mvn clean test jacoco:report`: executa unitários e gera o relatório JaCoCo em `target/site/jacoco/index.html`.
- `mvn clean verify`: executa o ciclo completo configurado e falha se a cobertura agregada ficar abaixo de 80%.
- Abra `target/site/jacoco/index.html` e confira `Line`, `Branch`, cobertura por classe e pacote.

Se o projeto possuir testes de integração, execute-os conforme o plugin e o perfil Maven adotados; Docker é obrigatório para Testcontainers.

## Execução e relato

- Execute `mvn test` ou `mvn clean test` para unitários.
- Execute `mvn clean verify` para reportar e validar o limite.
- Informe comando, resultado, cobertura observada e limitações de Docker/broker.
- Não alegue cobertura ou integração real sem execução efetiva.

## Critérios de aceite

- Domínio e serviços têm testes abrangentes para sucesso, falha e branches relevantes.
- Eventos são publicados apenas em transições válidas e sucesso da operação.
- Persistência real é testada por integração quando disponível.
- JaCoCo gera relatório e pode aplicar o limite de 80%.
- Nenhuma exclusão artificial ou alegação não medida é usada para atingir cobertura.
