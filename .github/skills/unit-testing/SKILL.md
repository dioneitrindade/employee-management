---
name: unit-testing
description: Orienta a criação e manutenção de testes unitários e de integração no Employee Management, com alta cobertura para domínio e serviços de aplicação, banco real via Testcontainers quando viável e testes de eventos Kafka.
---

# Skill: testes unitários e de integração

Use esta skill quando a tarefa solicitar criar, ampliar, revisar ou executar testes para o Employee Management.

## Escopo

- Esta skill contém instruções para testes. Criar, consultar ou executar a skill, por si só, **não altera código de produção, dependências ou configuração**.
- Implemente somente os testes solicitados, salvo autorização explícita para alterar código de produção ou build.
- Preserve a arquitetura hexagonal e os princípios SOLID nos testes: teste comportamento e contratos, sem acoplar domínio a Spring, JPA, Kafka ou detalhes internos desnecessários.
- O projeto usa Java 17, Maven, Spring Boot 3.4.x, JUnit 5 e `spring-boot-starter-test`; use as dependências já existentes antes de propor novas.

## Testes unitários obrigatórios

### Domínio

- Cubra regras e invariantes do domínio: estados válidos, transições, validações, casos-limite e resultados de sucesso/falha.
- Mantenha os testes puros e rápidos, sem iniciar Spring, abrir banco ou conectar a Kafka.
- Use nomes descritivos no padrão `deve<Resultado>Quando<Cenario>` ou equivalente consistente com o projeto.
- Verifique resultados observáveis e exceções esperadas; evite testar detalhes de implementação.

### Serviços de aplicação

- Cubra caminhos de sucesso, falhas e cenários de fronteira dos casos de uso.
- Use mocks/fakes dos ports de entrada e saída para isolar os serviços da infraestrutura.
- Verifique interações relevantes com ports, incluindo ordem quando for requisito funcional (por exemplo, persistência antes de enfileirar evento).
- Cubra cenários como entidade ausente, persistência falha, duplicidade, transição repetida e ausência de publicação quando a operação falha.
- Evite mockar o objeto sob teste, métodos triviais ou tipos de valor sem comportamento relevante.

## Testes de integração com banco real

- Testes de integração de persistência devem validar o mapeamento e comportamento contra um banco real, preferencialmente com Testcontainers e a mesma família/versão de banco usada nos ambientes alvo.
- Para o projeto, H2 pode continuar sendo útil em testes rápidos ou locais, mas não o trate como substituto integral de um banco real quando a compatibilidade de SQL, constraints, transações ou dialeto for importante.
- Testcontainers requer Docker disponível. Se o ambiente não tiver Docker, reporte a limitação claramente e não declare que o teste de integração executou.
- Não use mocks de repositório como evidência de teste de integração com banco.
- Isole estado entre testes, use dados independentes e limpe recursos/container de maneira confiável.
- Não altere configuração de produção, banco ou dependências somente para executar testes, sem solicitação explícita.

## Testes de eventos assíncronos

Quando houver produtores/consumidores Kafka na implementação:

- Teste unitariamente que os casos de uso gravam/publicam os eventos esperados somente após sucesso; garanta que falhas e transições repetidas não criem eventos indevidos.
- Valide payloads, `eventId`, tipo/versão, timestamp, chave da mensagem e campos mínimos, sem dados pessoais desnecessários.
- Teste consumidores quanto a persistência do histórico, logs/contexto relevante quando viável, idempotência de mensagens duplicadas, falhas e política de retry/DLT.
- Adicione testes de integração de publicação e consumo usando broker de teste, por exemplo `spring-kafka-test` ou Testcontainers Kafka, conforme compatibilidade e infraestrutura do projeto.
- Verifique que a persistência durável ocorre antes do ack/commit do offset.
- Não confunda testes com mocks com uma validação real de Kafka. Descreva claramente o nível de teste executado.
- Não dependa de serviço Kafka externo compartilhado nos testes automatizados.

## Cobertura

- Busque cobertura mínima de **80%** como meta sugerida, priorizando cobertura de linhas e branches de domínio e serviços de aplicação.
- Trate 80% como objetivo de qualidade, não como motivo para testes frágeis, artificiais ou que cubram apenas linhas sem validar comportamento.
- Identifique lacunas por classe/pacote e cubra branches relevantes, especialmente erros, validações, estado ausente e transições.
- Não ignore classes ou reduza o escopo do relatório para aparentar atingir o limite. Se uma exclusão for tecnicamente necessária, justifique e documente.
- Se o projeto ainda não tiver ferramenta de cobertura configurada, não altere o build sem autorização; reporte a configuração necessária ou use o mecanismo já disponível.
- Nunca afirme que a cobertura atingiu 80% sem executar relatório de cobertura e confirmar os números.

## Execução e relato

- Execute `mvn test` para a suíte unitária quando o ambiente permitir.
- Execute os testes de integração e relatório de cobertura apropriados quando ferramentas e infraestrutura estiverem disponíveis.
- Informe comandos executados, resultado observado, cobertura medida (se houver) e limitações, como indisponibilidade de Docker ou broker.
- Não declare que testes passaram ou que existe integração real sem execução efetiva.

## Critérios de aceite

- Domínio e serviços de aplicação têm testes unitários abrangentes para sucesso, erros e branches relevantes.
- Testes unitários permanecem isolados de banco, Kafka e Spring quando esses componentes não são o objeto do teste.
- Persistência é validada com banco real em testes de integração, preferencialmente via Testcontainers quando viável.
- Produtores e consumidores de eventos têm testes adequados ao nível unitário e, quando solicitado/viável, integração com broker.
- A meta sugerida de 80% é medida e reportada, sem alegações não verificadas.
- A skill não altera por conta própria a aplicação, build ou dependências.
